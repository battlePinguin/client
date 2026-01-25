package ru.globus.mdc.config;

import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerInterceptor;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.slf4j.MDC;

import java.util.Map;
import java.util.UUID;

@Slf4j
public class KafkaMdcInterceptor implements ConsumerInterceptor<Object, Object> {

    private static final String MDC_KEY_PROPERTY = "mdc.trace.mdc-key";
    private static final String JSON_FIELD_NAME_PROPERTY = "mdc.trace.json-field-name";
    private static final String ENABLE_TEMP_ID_PROPERTY = "mdc.trace.enable-temp-id";
    private static final String TEMP_ID_PREFIX_PROPERTY = "mdc.trace.temp-id-prefix";
    private static final String TEMP_ID_LENGTH_PROPERTY = "mdc.trace.temp-id-length";

    private String mdcKey = "operId";
    private String jsonFieldName = "operId";
    private boolean enableTempId = true;
    private String tempIdPrefix = "temp-";
    private int tempIdLength = 8;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public KafkaMdcInterceptor() {
    }

    @Override
    public ConsumerRecords<Object, Object> onConsume(ConsumerRecords<Object, Object> records) {
        if (records.isEmpty()) {
            return records;
        }

        records.forEach(record -> {
            String operId = extractOperId(record);
            if (operId != null) {
                MDC.put(mdcKey, operId);
                log.debug("Извлечен {} из Kafka сообщения: {}", mdcKey, operId);
            } else if (enableTempId) {
                String tempId = tempIdPrefix + 
                        UUID.randomUUID().toString().substring(0, tempIdLength);
                MDC.put(mdcKey, tempId);
                log.debug("Сгенерирован временный {} для Kafka сообщения: {}", mdcKey, tempId);
            }
        });

        return records;
    }

    @Override
    public void onCommit(Map<TopicPartition, OffsetAndMetadata> offsets) {
        MDC.remove(mdcKey);
    }

    @Override
    public void close() {
        MDC.remove(mdcKey);
    }

    @Override
    public void configure(Map<String, ?> configs) {
        if (configs.containsKey(MDC_KEY_PROPERTY)) {
            mdcKey = (String) configs.get(MDC_KEY_PROPERTY);
        }
        if (configs.containsKey(JSON_FIELD_NAME_PROPERTY)) {
            jsonFieldName = (String) configs.get(JSON_FIELD_NAME_PROPERTY);
        }
        if (configs.containsKey(ENABLE_TEMP_ID_PROPERTY)) {
            enableTempId = Boolean.parseBoolean(configs.get(ENABLE_TEMP_ID_PROPERTY).toString());
        }
        if (configs.containsKey(TEMP_ID_PREFIX_PROPERTY)) {
            tempIdPrefix = (String) configs.get(TEMP_ID_PREFIX_PROPERTY);
        }
        if (configs.containsKey(TEMP_ID_LENGTH_PROPERTY)) {
            tempIdLength = Integer.parseInt(configs.get(TEMP_ID_LENGTH_PROPERTY).toString());
        }
        log.debug("KafkaMdcInterceptor настроен: mdcKey={}, jsonFieldName={}, enableTempId={}", 
                mdcKey, jsonFieldName, enableTempId);
    }

    private String extractOperId(org.apache.kafka.clients.consumer.ConsumerRecord<Object, Object> record) {
        try {
            Object value = record.value();
            if (value == null) {
                return null;
            }

            if (value instanceof Map<?, ?> map) {
                Object operIdObj = map.get(jsonFieldName);
                if (operIdObj != null) {
                    String operIdString = operIdObj.toString();
                    try {
                        UUID.fromString(operIdString);
                        return operIdString;
                    } catch (IllegalArgumentException e) {
                        log.debug("Невалидный UUID формат в Kafka сообщении: {}", operIdString);
                        return null;
                    }
                }
            } else if (value instanceof String json) {
                return extractOperIdFromJson(json);
            } else if (value instanceof byte[] bytes) {
                return extractOperIdFromJson(new String(bytes));
            } else {
                try {
                    java.lang.reflect.Method getOperIdMethod = value.getClass().getMethod("getOperId");
                    Object operIdObj = getOperIdMethod.invoke(value);
                    if (operIdObj != null) {
                        String operIdString = operIdObj.toString();
                        try {
                            UUID.fromString(operIdString);
                            return operIdString;
                        } catch (IllegalArgumentException e) {
                            log.debug("Невалидный UUID формат в Kafka сообщении: {}", operIdString);
                            return null;
                        }
                    }
                } catch (Exception e) {
                    log.debug("Не удалось извлечь {} из Kafka сообщения через рефлексию: {}", 
                            mdcKey, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.debug("Ошибка при извлечении {} из Kafka сообщения: {}", 
                    mdcKey, e.getMessage());
        }

        return null;
    }

    private String extractOperIdFromJson(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode operIdNode = root.get(jsonFieldName);
            if (operIdNode == null || operIdNode.isNull()) {
                return null;
            }
            String operIdString = operIdNode.asText();
            try {
                UUID.fromString(operIdString);
                return operIdString;
            } catch (IllegalArgumentException e) {
                log.debug("Невалидный UUID формат в Kafka сообщении: {}", operIdString);
                return null;
            }
        } catch (Exception e) {
            log.debug("Ошибка при разборе JSON Kafka сообщения: {}", e.getMessage());
            return null;
        }
    }
}
