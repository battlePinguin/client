package globus_lab_bank.client_service.exception;

import globus_lab_bank.client_service.dto.ClientResponse409Dto;
import globus_lab_bank.client_service.dto.ValidationErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PhoneConflictException.class)
    public ResponseEntity<ClientResponse409Dto> handlePhoneConflict(PhoneConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getResponse());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorDto> handleValidation(MethodArgumentNotValidException ex) {

        FieldError fieldError = ex.getBindingResult().getFieldError();
        if (fieldError == null) {
            ValidationErrorDto dto = new ValidationErrorDto("0100", "Ошибка валидации входных данных", null);
            return ResponseEntity.badRequest().body(dto);
        }

        String field = fieldError.getField();
        String code;
        String messageTemplate;
        String validationCode = fieldError.getCode();
        if ("NotNull".equals(validationCode) || "NotBlank".equals(validationCode)) {
            code = "0100";
            messageTemplate = "Не заполнено поле %s";
        } else {
            code = "0103";
            messageTemplate = "Некорректное значение поля %s";
        }

        String message = String.format(messageTemplate, field);

        ValidationErrorDto dto = new ValidationErrorDto(code, message, field);
        return ResponseEntity.badRequest().body(dto);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ValidationErrorDto> handleBadJson(HttpMessageNotReadableException ex) {
        ValidationErrorDto dto = new ValidationErrorDto("0102", "Неверный тип данных одного из полей", null);
        return ResponseEntity.badRequest().body(dto);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ValidationErrorDto> handleUnexpected(Exception ex) {
        ValidationErrorDto dto =
                new ValidationErrorDto("500", "Ошибка сервера", null);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(dto);
    }
}