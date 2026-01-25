package globus_lab_bank.client_service.kafka.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import globus_lab_bank.client_service.model.entity.OutboxEvent;
import globus_lab_bank.client_service.model.entity.OutboxStatus;
import globus_lab_bank.client_service.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topics.client-info-v1}")
    private String topic;

    private static final int BATCH_SIZE = 50;
    private static final int MAX_ATTEMPTS = 10;

    private static final long PROCESSING_LEASE_SECONDS = 60;

    private static final long BASE_BACKOFF_SECONDS = 1;
    private static final long MAX_BACKOFF_SECONDS = 300;

    @Scheduled(fixedDelayString = "${outbox.publisher.fixed-delay-ms:1000}")
    public void tick() {
        log.debug("Starting outbox publisher tick");
        List<OutboxEvent> batch = lockAndMarkProcessing(BATCH_SIZE);
        log.debug("Locked {} events for processing", batch.size());

        for (OutboxEvent event : batch) {
            try {
                log.debug("Processing outbox event: id={}, type={}", event.getId(), event.getEventType());
                sendSync(event);
                markSent(event.getId());
                log.info("Successfully sent outbox event: id={}, type={}", event.getId(), event.getEventType());
            } catch (Exception e) {
                log.error("Failed to send outbox event: id={}, type={}", event.getId(), event.getEventType(), e);
                markFailure(event.getId(), e);
            }
        }

        if (!batch.isEmpty()) {
            log.debug("Completed processing {} outbox events", batch.size());
        }
    }

    @Transactional
    public List<OutboxEvent> lockAndMarkProcessing(int limit) {
        List<OutboxEvent> batch = outboxEventRepository.lockNextBatch(limit);
        if (batch.isEmpty()) {
            return batch;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime leaseUntil = now.plusSeconds(PROCESSING_LEASE_SECONDS);

        for (OutboxEvent event : batch) {
            event.setStatus(OutboxStatus.PROCESSING);
            event.setUpdatedAt(now);
            event.setNextAttemptAt(leaseUntil);
        }

        outboxEventRepository.saveAll(batch);
        return batch;
    }

    private void sendSync(OutboxEvent event) throws Exception {
        log.debug("Sending outbox event to Kafka topic: {}", topic);
        String payload;
        try {
            payload = objectMapper.writeValueAsString(event.getPayload());
            log.debug("Serialized payload for event {}: {}", event.getId(), payload);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize payload for event {}", event.getId(), e);
            throw new IllegalStateException("Cannot serialize outbox payload to JSON string", e);
        }

        kafkaTemplate.send(topic, payload).get(5, TimeUnit.SECONDS);
        log.debug("Successfully sent message to Kafka topic: {}", topic);
    }

    @Transactional
    public void markSent(UUID id) {
        log.debug("Marking outbox event as sent: {}", id);
        OutboxEvent event = outboxEventRepository.findById(id).orElseThrow();
        event.setStatus(OutboxStatus.SENT);
        event.setUpdatedAt(LocalDateTime.now());
        event.setLastError(null);
        outboxEventRepository.save(event);
        log.debug("Successfully marked outbox event as sent: {}", id);
    }

    @Transactional
    public void markFailure(UUID id, Exception e) {
        log.debug("Marking outbox event as failed: {}", id);
        OutboxEvent event = outboxEventRepository.findById(id).orElseThrow();

        int attempts = event.getAttempts() + 1;
        event.setAttempts(attempts);

        LocalDateTime now = LocalDateTime.now();
        event.setUpdatedAt(now);

        String msg = (e.getMessage() == null) ? e.getClass().getName() : e.getClass().getName() + ": " + e.getMessage();
        event.setLastError(truncate(msg, 2000));

        if (attempts >= MAX_ATTEMPTS) {
            event.setStatus(OutboxStatus.FAILED);
            log.warn("Outbox event failed permanently after {} attempts: {}", attempts, id);
        } else {
            event.setStatus(OutboxStatus.RETRY);
            long backoff = Math.min(MAX_BACKOFF_SECONDS, BASE_BACKOFF_SECONDS * (1L << Math.min(attempts, 10)));
            event.setNextAttemptAt(now.plusSeconds(backoff));
            log.info("Outbox event scheduled for retry in {} seconds (attempt {}): {}", backoff, attempts, id);
        }

        outboxEventRepository.save(event);
    }

    private static String truncate(String s, int maxLen) {
        if (s == null || s.length() <= maxLen) return s;
        return s.substring(0, maxLen);
    }
}