package globus_lab_bank.client_service.exception;

import globus_lab_bank.client_service.dto.ClientResponse409Dto;
import lombok.Getter;

@Getter
public class PhoneConflictException extends RuntimeException {

    private final ClientResponse409Dto response;

    public PhoneConflictException(ClientResponse409Dto response) {
        super(response.getMessage());
        this.response = response;
    }
}