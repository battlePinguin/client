package globus_lab_bank.client_service.model.entity;

import globus_lab_bank.client_service.repository.ClientRepository;
import globus_lab_bank.client_service.repository.PassportRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@Transactional
public class PassportTest {

    @Autowired
    private PassportRepository passportRepository;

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

        Passport passport = new Passport();
        passport.setClientId(clientId);
        passport.setIssuedBy("МВД по Санкт-Петербургу и ЛО");
        passport.setSeries("4256");
        passport.setNumber("344678");
        passport.setDivisionCode("330-450");
        passport.setDateOfBirth(LocalDate.of(1990, 5, 23));
        passport.setDateOfIssue(LocalDate.of(2026,5,23));
        passport.setIsActive(true);

        Passport saved = passportRepository.saveAndFlush(passport);
        UUID id = saved.getId();

        Passport fromDb = passportRepository.findById(id).orElseThrow();

        assertThat(fromDb.getCreateDateTime()).isNotNull();
        assertThat(fromDb.getUpdateDateTime()).isNotNull();

        LocalDateTime createdAt = fromDb.getCreateDateTime();
        LocalDateTime updatedAt = fromDb.getUpdateDateTime();

        fromDb.setIssuedBy("Изменено");
        passportRepository.saveAndFlush(fromDb);

        Passport updatedFrom = passportRepository.findById(id).orElseThrow();

        assertThat(updatedFrom.getCreateDateTime()).isEqualTo(createdAt);
        assertThat(updatedFrom.getUpdateDateTime()).isAfter(updatedAt);
    }
}