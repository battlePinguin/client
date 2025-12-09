package globus_lab_bank.client_service.model.entity;

import globus_lab_bank.client_service.repository.AddressRepository;
import globus_lab_bank.client_service.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@Transactional
public class AddressTest {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Test
    void creationTimestamp_and_updateTimestamp() {
        Client client = new Client();
        client.setFirstName("Иван");
        client.setLastName("Иванов");
        client.setInn("456321987654");
        client.setSnils("23419563876543");

        Client savedClient = clientRepository.saveAndFlush(client);
        UUID clientId = savedClient.getId();

        Address address = new Address();
        address.setClientId(clientId);
        address.setPostalCode("231245");
        address.setRegion("Ленинградская область");
        address.setCity("Пушкин");
        address.setStreet("Тверская");
        address.setHouse("1");
        address.setHousing(null);
        address.setBuilding(null);
        address.setFlat("10");
        address.setIsActive(true);

        address.setAddressType(AddressType.REGISTRATION);

        Address saved = addressRepository.saveAndFlush(address);
        UUID id = saved.getId();

        Address fromDb = addressRepository.findById(id).orElseThrow();

        assertThat(fromDb.getCreateDateTime()).isNotNull();
        assertThat(fromDb.getUpdateDateTime()).isNotNull();

        LocalDateTime createdAt = fromDb.getCreateDateTime();
        LocalDateTime updatedAt = fromDb.getUpdateDateTime();

        fromDb.setStreet("Изменено");
        addressRepository.saveAndFlush(fromDb);

        Address updatedFrom = addressRepository.findById(id).orElseThrow();

        assertThat(updatedFrom.getCreateDateTime()).isEqualTo(createdAt);
        assertThat(updatedFrom.getUpdateDateTime()).isAfter(updatedAt);
    }
}