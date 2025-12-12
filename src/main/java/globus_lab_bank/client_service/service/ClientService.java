package globus_lab_bank.client_service.service;

import globus_lab_bank.client_service.dto.ClientCreateRequestDto;
import globus_lab_bank.client_service.dto.ClientResponse201Dto;

public interface ClientService {

    ClientResponse201Dto createOrGetClient(ClientCreateRequestDto request);
}