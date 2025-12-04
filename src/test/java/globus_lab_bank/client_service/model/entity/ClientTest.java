package globus_lab_bank.client_service.model.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ClientTest {

    @Test
    void prePersist_setsCreateAndUpdateDataTime() {
        Client client = new Client();

        assertThat(client.getCreateDateTime()).isNull();
        assertThat(client.getUpdateDateTime()).isNull();

        client.prePersist();

        assertThat(client.getCreateDateTime()).isNotNull();
        assertThat(client.getUpdateDateTime()).isNotNull();

        assertThat(client.getCreateDateTime()).isEqualTo(client.getUpdateDateTime());
    }

    @Test
    void preUpdate_updatesOnlyUpdateDateTime() throws InterruptedException {
        Client client = new Client();

        client.prePersist();
        LocalDateTime created = client.getCreateDateTime();
        LocalDateTime firstUpdated = client.getUpdateDateTime();

        Thread.sleep(5);

        client.preUpdate();

        assertThat(client.getCreateDateTime()).isEqualTo(created);

        assertThat(client.getUpdateDateTime()).isAfter(firstUpdated);
    }
}