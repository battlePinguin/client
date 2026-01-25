package ru.globus.mdc.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import ru.globus.mdc.properties.MdcTraceProperties;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@org.springframework.boot.autoconfigure.condition.ConditionalOnClass(name = "org.springframework.kafka.core.DefaultKafkaConsumerFactory")
public class KafkaMdcBeanPostProcessor implements BeanPostProcessor {

    private final MdcTraceProperties properties;

    public KafkaMdcBeanPostProcessor(MdcTraceProperties properties) {
        this.properties = properties;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof DefaultKafkaConsumerFactory<?, ?> consumerFactory) {
            Map<String, Object> configProps = new HashMap<>(consumerFactory.getConfigurationProperties());
            String interceptorClass = "ru.globus.mdc.config.KafkaMdcInterceptor";
            String existingInterceptors = (String) configProps.get(ConsumerConfig.INTERCEPTOR_CLASSES_CONFIG);
            
            if (existingInterceptors != null && !existingInterceptors.isEmpty()) {
                if (!existingInterceptors.contains(interceptorClass)) {
                    configProps.put(ConsumerConfig.INTERCEPTOR_CLASSES_CONFIG, 
                            existingInterceptors + "," + interceptorClass);
                }
            } else {
                configProps.put(ConsumerConfig.INTERCEPTOR_CLASSES_CONFIG, interceptorClass);
            }

            configProps.put("mdc.trace.mdc-key", properties.getMdcKey());
            configProps.put("mdc.trace.json-field-name", properties.getJsonFieldName());
            configProps.put("mdc.trace.enable-temp-id", String.valueOf(properties.isEnableTempId()));
            configProps.put("mdc.trace.temp-id-prefix", properties.getTempIdPrefix());
            configProps.put("mdc.trace.temp-id-length", String.valueOf(properties.getTempIdLength()));

            DefaultKafkaConsumerFactory<Object, Object> newFactory = 
                    new DefaultKafkaConsumerFactory<>(configProps);
            
            log.info("Kafka MDC Interceptor добавлен в ConsumerFactory: {}", beanName);
            return newFactory;
        }
        
        return bean;
    }
}

