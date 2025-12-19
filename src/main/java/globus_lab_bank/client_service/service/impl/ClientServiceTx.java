package globus_lab_bank.client_service.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import globus_lab_bank.client_service.dto.ClientCreateRequestDto;
import globus_lab_bank.client_service.dto.ClientResponse201Dto;
import globus_lab_bank.client_service.dto.ClientResponse409Dto;
import globus_lab_bank.client_service.dto.kafka.ClientInfoAttributesDto;
import globus_lab_bank.client_service.dto.kafka.ClientInfoEventDto;
import globus_lab_bank.client_service.dto.kafka.ClientInfoHeadersDto;
import globus_lab_bank.client_service.exception.PhoneConflictException;
import globus_lab_bank.client_service.model.entity.*;
import globus_lab_bank.client_service.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientServiceTx {

    private final ClientRepository clientRepository;
    private final PassportRepository passportRepository;
    private final AddressRepository addressRepository;
    private final ContactRepository contactRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public ClientResponse201Dto doCreateOrGetClient(ClientCreateRequestDto request) {

        Optional<Contact> contactByPhoneOpt = contactRepository.findByPhone(request.getPhone());

        if (contactByPhoneOpt.isPresent()) {
            Contact contact = contactByPhoneOpt.get();

            Client client = clientRepository.findById(contact.getClientId()).orElseThrow();

            Passport passport = passportRepository.findByClientId(client.getId()).orElseThrow();

            boolean samePassport = passport.getSeries().equals(request.getPassportSeries())
                    && passport.getNumber().equals(request.getPassportNumber());

            if (!samePassport) {
                ClientResponse409Dto conflictResponse = new ClientResponse409Dto(
                        request.getClaimId(),
                        request.getOperId(),
                        request.getPhone(),
                        "Номер телефона принадлежит другому профилю"
                );
                throw new PhoneConflictException(conflictResponse);
            }

            return handleExistingClient(client, passport, request);
        }

        Optional<Passport> passportOpt = passportRepository.findBySeriesAndNumber(
                request.getPassportSeries(),
                request.getPassportNumber()
        );

        if (passportOpt.isEmpty()) {
            Client newClient = createClientEntity(request);
            clientRepository.save(newClient);

            Passport newPassport = createPassportEntity(request, newClient.getId());
            passportRepository.save(newPassport);

            Address address = createAddressEntity(request, newClient.getId());
            addressRepository.save(address);

            Contact contact = createContactEntity(request, newClient.getId());
            contactRepository.save(contact);

            outboxEventRepository.save(
                    createOutboxEvent("new_client", request.getOperId(), newClient, newPassport, contact)
            );

            return buildResponse201(newClient, request, "Клиент успешно создан");
        } else {
            Passport passport = passportOpt.get();
            Client client = clientRepository.findById(passport.getClientId()).orElseThrow();
            return handleExistingClient(client, passport, request);
        }
    }

    private ClientResponse201Dto handleExistingClient(Client client, Passport passport, ClientCreateRequestDto request) {

        Optional<Contact> contactOpt = contactRepository.findByClientId(client.getId());
        boolean isNewContact = contactOpt.isEmpty();

        Contact contact = contactOpt.orElseGet(() -> createContactEntity(request, client.getId()));

        boolean changed = isNewContact;

        String oldPhone = contact.getPhone();
        String newPhone = request.getPhone();
        contact.setPhone(newPhone);
        if (newPhone != null && !newPhone.equals(oldPhone)) {
            changed = true;
        }

        String newEmail = request.getEmail();
        if (newEmail != null && !newEmail.equals(contact.getEmail())) {
            contact.setEmail(newEmail);
            changed = true;
        }

        Boolean newIsEmail = request.getIsEmail();
        if (newIsEmail != null && !newIsEmail.equals(contact.getIsEmail())) {
            contact.setIsEmail(newIsEmail);
            changed = true;
        }

        Boolean newIsPush = request.getIsPush();
        if (newIsPush != null && !newIsPush.equals(contact.getIsPush())) {
            contact.setIsPush(newIsPush);
            changed = true;
        }

        if (changed) {
            contactRepository.save(contact);
        }

        outboxEventRepository.save(
                createOutboxEvent("existing_client", request.getOperId(), client, passport, contact)
        );

        return buildResponse201(client, request, "Найден клиент");
    }

    private OutboxEvent createOutboxEvent(
            String headersEventType,
            UUID operId,
            Client client,
            Passport passport,
            Contact contact
    ) {
        String email = contact.getEmail();

        boolean isEmail = email != null && Boolean.TRUE.equals(contact.getIsEmail());

        ClientInfoEventDto dto = new ClientInfoEventDto(
                new ClientInfoHeadersDto(headersEventType),
                new ClientInfoAttributesDto(
                        operId,
                        client.getId(),
                        client.getFirstName(),
                        client.getLastName(),
                        client.getMiddleName(),
                        passport.getDateOfBirth(),
                        email,
                        contact.getPhone(),
                        isEmail,
                        Boolean.TRUE.equals(contact.getIsPush())
                )
        );

        JsonNode payload = objectMapper.valueToTree(dto);

        LocalDateTime now = LocalDateTime.now();

        OutboxEvent outbox = new OutboxEvent();
        outbox.setEventType("client_info_v1");
        outbox.setAggregateId(client.getId());
        outbox.setPayload(payload);
        outbox.setStatus(OutboxStatus.NEW);
        outbox.setAttempts(0);
        outbox.setNextAttemptAt(now);
        outbox.setCreatedAt(now);
        outbox.setUpdatedAt(now);
        outbox.setLastError(null);

        return outbox;
    }

    private Client createClientEntity(ClientCreateRequestDto request) {
        Client client = new Client();
        client.setFirstName(request.getFirstName());
        client.setLastName(request.getLastName());
        client.setMiddleName(request.getMiddleName());
        client.setInn(request.getInn());
        client.setSnils(request.getSnils());
        return client;
    }

    private Passport createPassportEntity(ClientCreateRequestDto request, UUID clientId) {
        Passport passport = new Passport();
        passport.setClientId(clientId);
        passport.setSeries(request.getPassportSeries());
        passport.setNumber(request.getPassportNumber());
        passport.setDateOfBirth(request.getDateOfBirth());
        passport.setDateOfIssue(request.getPassportDateOfIssue());
        passport.setIssuedBy(request.getPassportIssuedBy());
        passport.setDivisionCode(request.getPassportDivisionCode());
        passport.setIsActive(true);
        return passport;
    }

    private Address createAddressEntity(ClientCreateRequestDto request, UUID clientId) {
        Address address = new Address();
        address.setClientId(clientId);
        address.setPostalCode(request.getPostalCode());
        address.setRegion(request.getRegion());
        address.setCity(request.getCity());
        address.setStreet(request.getStreet());
        address.setHouse(request.getHouse());
        address.setHousing(request.getHousing());
        address.setBuilding(request.getBuilding());
        address.setFlat(request.getFlat());
        address.setAddressType(AddressType.REGISTRATION);
        address.setIsActive(true);
        return address;
    }

    private Contact createContactEntity(ClientCreateRequestDto request, UUID clientId) {
        Contact contact = new Contact();
        contact.setClientId(clientId);
        contact.setPhone(request.getPhone());
        contact.setEmail(request.getEmail());
        contact.setIsEmail(Boolean.TRUE.equals(request.getIsEmail()));
        contact.setIsPush(Boolean.TRUE.equals(request.getIsPush()));
        return contact;
    }

    private ClientResponse201Dto buildResponse201(Client client, ClientCreateRequestDto request, String message) {
        return new ClientResponse201Dto(
                client.getId(),
                request.getClaimId(),
                request.getOperId(),
                client.getFirstName(),
                client.getLastName(),
                client.getMiddleName(),
                client.getInn(),
                client.getSnils(),
                request.getPassportSeries(),
                request.getPassportNumber(),
                request.getDateOfBirth(),
                request.getPassportDateOfIssue(),
                request.getPassportIssuedBy(),
                request.getPassportDivisionCode(),
                request.getPostalCode(),
                request.getRegion(),
                request.getCity(),
                request.getStreet(),
                request.getHouse(),
                request.getHousing(),
                request.getBuilding(),
                request.getFlat(),
                request.getEmail(),
                request.getPhone(),
                message
        );
    }
}