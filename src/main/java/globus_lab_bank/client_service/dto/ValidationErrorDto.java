package globus_lab_bank.client_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ValidationErrorDto {

    private String code;
    private String message;
    private String field;
}