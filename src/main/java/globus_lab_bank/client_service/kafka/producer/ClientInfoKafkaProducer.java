package globus_lab_bank.client_service.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import globus_lab_bank.client_service.dto.kafka.ClientInfoEventDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClientInfoKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topics.client-info-v1}")
    private String topic;

    public void send(ClientInfoEventDto event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Не удалось сериализовать ClientInfoEventDto в JSON", e);
        }
    }
}