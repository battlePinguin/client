package ru.globus.mdc.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import ru.globus.mdc.properties.MdcTraceProperties;

@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(MdcTraceProperties.class)
public class MdcTraceAutoConfiguration implements WebMvcConfigurer {

    private final MdcTraceProperties properties;
    private final ObjectMapper objectMapper;

    public MdcTraceAutoConfiguration(MdcTraceProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        log.info("MDC Trace Starter автоконфигурация активирована: mdcKey={}, jsonFieldName={}", 
                properties.getMdcKey(), properties.getJsonFieldName());
    }

    @Bean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass(name = "org.springframework.web.servlet.HandlerInterceptor")
    public FilterRegistrationBean<OperIdExtractionFilter> operIdExtractionFilterRegistration() {
        FilterRegistrationBean<OperIdExtractionFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new OperIdExtractionFilter(properties, objectMapper));
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        registration.setName("operIdExtractionFilter");
        return registration;
    }

    @Bean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass(name = "org.springframework.web.servlet.HandlerInterceptor")
    public MdcInterceptor mdcInterceptor() {
        return new MdcInterceptor(properties);
    }

    @Override
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public void addInterceptors(@org.springframework.lang.NonNull InterceptorRegistry registry) {
        registry.addInterceptor(mdcInterceptor())
                .addPathPatterns("/**");
    }

    @Bean
    @ConditionalOnClass(name = "org.springframework.kafka.core.DefaultKafkaConsumerFactory")
    public KafkaMdcBeanPostProcessor kafkaMdcBeanPostProcessor() {
        return new KafkaMdcBeanPostProcessor(properties);
    }

    @Bean
    @ConditionalOnClass(name = "reactor.core.publisher.Hooks")
    public ReactorMdcHook reactorMdcHook() {
        return new ReactorMdcHook(properties);
    }
}
