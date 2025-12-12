package globus_lab_bank.client_service.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class ClientCreateRequestDto {

    @NotBlank
    private String claimId;

    @NotNull
    private UUID operId;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    private String middleName;

    @NotBlank
    @Pattern(regexp = "^(\\d{10}|\\d{12})$", message = "ИНН должен содержать 10 или 12 цифр")
    private String inn;

    @NotBlank
    @Pattern(regexp = "^\\d{3}-\\d{3}-\\d{3} \\d{2}$", message = "СНИЛС имеет неверный формат")
    private String snils;

    @NotBlank
    @Pattern(regexp = "^\\d{4}$", message = "Серия должна содержать 4 цифры")
    private String passportSeries;

    @NotBlank
    @Pattern(regexp = "^\\d{6}$", message = "Номер паспорта должен содержать 6 цифр")
    private String passportNumber;

    @NotNull
    private LocalDate dateOfBirth;

    @NotNull
    private LocalDate passportDateOfIssue;

    @NotBlank
    private String passportIssuedBy;

    @NotBlank
    @Pattern(regexp = "^\\d{3}-\\d{3}$", message = "Код подразделения должен быть в формате ХХХ-ХХХ")
    private String passportDivisionCode;

    @NotBlank
    private String postalCode;

    @NotBlank
    private String region;

    @NotBlank
    private String city;

    @NotBlank
    private String street;

    @NotBlank
    private String house;

    private String housing;
    private String building;
    private String flat;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Pattern(regexp = "^\\+7\\d{10}$", message = "Телефон должен быть в формате +7XXXXXXXXXX")
    private String phone;

    @NotNull
    private Boolean isEmail;

    @NotNull
    private Boolean isPush;
}