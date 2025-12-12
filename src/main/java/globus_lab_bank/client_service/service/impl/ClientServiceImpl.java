package globus_lab_bank.client_service.service.impl;

import globus_lab_bank.client_service.dto.ClientCreateRequestDto;
import globus_lab_bank.client_service.dto.ClientResponse201Dto;
import globus_lab_bank.client_service.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientServiceTx clientServiceTx;

    @Override
    @Retryable(
            retryFor = DataAccessException.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 500, maxDelay = 5000, multiplier = 2)
    )
    public ClientResponse201Dto createOrGetClient(ClientCreateRequestDto request) {
        return clientServiceTx.doCreateOrGetClient(request);
    }

    @Recover
    public ClientResponse201Dto recover(DataAccessException ex, ClientCreateRequestDto request) {
        throw new RuntimeException("Ошибка при работе с БД", ex);
    }
}