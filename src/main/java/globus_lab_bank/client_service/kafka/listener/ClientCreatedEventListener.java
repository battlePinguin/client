package globus_lab_bank.client_service.kafka.listener;

import globus_lab_bank.client_service.dto.kafka.ClientInfoAttributesDto;
import globus_lab_bank.client_service.dto.kafka.ClientInfoEventDto;
import globus_lab_bank.client_service.dto.kafka.ClientInfoHeadersDto;
import globus_lab_bank.client_service.event.ClientInfoEvent;
import globus_lab_bank.client_service.kafka.producer.ClientInfoKafkaProducer;
import globus_lab_bank.client_service.model.entity.Contact;
import globus_lab_bank.client_service.model.entity.Passport;
import globus_lab_bank.client_service.repository.ClientRepository;
import globus_lab_bank.client_service.repository.ContactRepository;
import globus_lab_bank.client_service.repository.PassportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ClientCreatedEventListener {

    private final ClientRepository clientRepository;
    private final PassportRepository passportRepository;
    private final ContactRepository contactRepository;
    private final ClientInfoKafkaProducer producer;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(ClientInfoEvent event) {

        var client = clientRepository.findById(event.clientId()).orElseThrow();
        Passport passport = passportRepository.findByClientId(client.getId()).orElseThrow();
        Contact contact = contactRepository.findByClientId(client.getId()).orElseThrow();

        String email = contact.getEmail();

        boolean isEmail = email != null && Boolean.TRUE.equals(contact.getIsEmail());

        ClientInfoEventDto kafkaEvent = new ClientInfoEventDto(
                new ClientInfoHeadersDto(event.eventType()),
                new ClientInfoAttributesDto(
                        event.operId(),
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

        producer.send(kafkaEvent);
    }
}