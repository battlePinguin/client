package globus_lab_bank.client_service.dto.kafka;

import java.time.LocalDate;
import java.util.UUID;

public record ClientInfoEventDto(
        UUID operId,
        UUID clientId,
        String firstName,
        String lastName,
        String middleName,
        LocalDate dateOfBirth,
        String email,
        String phone,
        boolean isEmail,
        boolean isPush
) {}