package globus_lab_bank.client_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class ClientResponse409Dto {

    private String claimId;
    private UUID operId;
    private String phone;
    private String message;
}