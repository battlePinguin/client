package globus_lab_bank.client_service.model.entity;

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
public class ClientTest {

    @Autowired
    private ClientRepository clientRepository;

    @Test
    void creationTimestamp_and_updateTimestamp() {
        Client client = new Client();
        client.setFirstName("Иван");
        client.setLastName("Иванов");
        client.setInn("234129836712");
        client.setSnils("92734651231234");

        Client saved = clientRepository.saveAndFlush(client);
        UUID id = saved.getId();

        Client fromDb = clientRepository.findById(id).orElseThrow();

        assertThat(fromDb.getCreateDateTime()).isNotNull();
        assertThat(fromDb.getUpdateDateTime()).isNotNull();

        LocalDateTime createdAt = fromDb.getCreateDateTime();
        LocalDateTime updatedAt = fromDb.getUpdateDateTime();

        fromDb.setFirstName("Изменено");
        clientRepository.saveAndFlush(fromDb);

        Client updatedFrom = clientRepository.findById(id).orElseThrow();

        assertThat(updatedFrom.getUpdateDateTime()).isAfter(updatedAt);
        assertThat(updatedFrom.getCreateDateTime()).isEqualTo(createdAt);
    }
}