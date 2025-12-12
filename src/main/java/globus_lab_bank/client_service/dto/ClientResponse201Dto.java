package globus_lab_bank.client_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
public class ClientResponse201Dto {

    private UUID clientId;
    private String claimId;
    private UUID operId;
    private String firstName;
    private String lastName;
    private String middleName;
    private String inn;
    private String snils;
    private String passportSeries;
    private String passportNumber;
    private LocalDate dateOfBirth;
    private LocalDate passportDateOfIssue;
    private String passportIssuedBy;
    private String passportDivisionCode;
    private String postalCode;
    private String region;
    private String city;
    private String street;
    private String house;
    private String housing;
    private String building;
    private String flat;
    private String email;
    private String phone;
    private String message;
}