package globus_lab_bank.client_service.controller;

import globus_lab_bank.client_service.dto.ClientCreateRequestDto;
import globus_lab_bank.client_service.dto.ClientResponse201Dto;
import globus_lab_bank.client_service.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping("/client/ping")
    public String ping() {
        return "client-service-ok";
    }

    @PostMapping("/v1/clients")
    public ResponseEntity<ClientResponse201Dto> createClient(
            @Valid @RequestBody ClientCreateRequestDto request
    ) {
        ClientResponse201Dto response = clientService.createOrGetClient(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}