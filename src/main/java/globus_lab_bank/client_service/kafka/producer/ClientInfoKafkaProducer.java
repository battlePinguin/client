package globus_lab_bank.client_service.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import globus_lab_bank.client_service.dto.kafka.ClientInfoEventDto;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class ClientInfoKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topics.client-info-v1}")
    private String topic;

    public void send(ClientInfoEventDto event, String eventType) {
        try {
                String payload = objectMapper.writeValueAsString(event);

                ProducerRecord<String, String> record = new ProducerRecord<>(topic, payload);
                record.headers().add("eventType", eventType.getBytes(StandardCharsets.UTF_8));
                kafkaTemplate.send(record);
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Не удалось сериализовать ClientInfoEventDto в JSON", e);
            }
        }
    }