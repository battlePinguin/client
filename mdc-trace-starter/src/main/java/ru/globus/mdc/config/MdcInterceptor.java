package ru.globus.mdc.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.servlet.HandlerInterceptor;
import ru.globus.mdc.properties.MdcTraceProperties;

import java.util.UUID;

@Slf4j
public class MdcInterceptor implements HandlerInterceptor {

    private final MdcTraceProperties properties;

    public MdcInterceptor(MdcTraceProperties properties) {
        this.properties = properties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String operId = (String) request.getAttribute(properties.getRequestAttributeKey());
        
        if (operId != null) {
            MDC.put(properties.getMdcKey(), operId);
        } else if (properties.isEnableTempId()) {
            String tempId = properties.getTempIdPrefix() + 
                    UUID.randomUUID().toString().substring(0, properties.getTempIdLength());
            MDC.put(properties.getMdcKey(), tempId);
        }
        
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        MDC.remove(properties.getMdcKey());
    }
}

