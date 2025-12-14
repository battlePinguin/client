package globus_lab_bank.client_service.dto.kafka;

public record ClientInfoEventDto(ClientInfoHeadersDto headers, ClientInfoAttributesDto attributes) {}