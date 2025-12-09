package globus_lab_bank.client_service.model.entity;

import globus_lab_bank.client_service.repository.ClientRepository;
import globus_lab_bank.client_service.repository.ContactRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@Transactional
public class ContactTest {

    @Autowired
    private ContactRepository contactRepository;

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

        Contact contact = new Contact();
        contact.setClientId(clientId);
        contact.setEmail("test@Gmail.com");
        contact.setPhone("+79123452132");
        contact.setIsPush(true);
        contact.setIsEmail(true);

        Contact saved = contactRepository.saveAndFlush(contact);
        UUID id = saved.getId();

        Contact fromDb = contactRepository.findById(id).orElseThrow();

        assertThat(fromDb.getCreateDateTime()).isNotNull();
        assertThat(fromDb.getUpdateDateTime()).isNotNull();

        LocalDateTime createdAt = fromDb.getCreateDateTime();
        LocalDateTime updatedAt = fromDb.getUpdateDateTime();

        fromDb.setPhone("Изменено");
        contactRepository.saveAndFlush(fromDb);

        Contact updatedFrom = contactRepository.findById(id).orElseThrow();

        assertThat(updatedFrom.getCreateDateTime()).isEqualTo(createdAt);
        assertThat(updatedFrom.getUpdateDateTime()).isAfter(updatedAt);
    }
}