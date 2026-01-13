package globus_lab_bank.client_service.model.entity;

public enum OutboxStatus {
    NEW,
    PROCESSING,
    SENT,
    RETRY,
    FAILED
}