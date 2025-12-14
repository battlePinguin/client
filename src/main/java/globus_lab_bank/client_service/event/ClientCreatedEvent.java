package globus_lab_bank.client_service.event;

import java.time.LocalDate;
import java.util.UUID;

public record ClientCreatedEvent(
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