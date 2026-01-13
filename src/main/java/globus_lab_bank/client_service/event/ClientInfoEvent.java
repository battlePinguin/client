package globus_lab_bank.client_service.event;

import java.util.UUID;

public record ClientInfoEvent(String eventType, UUID operId, UUID clientId) {
}