package ru.globus.mdc.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.globus.mdc.properties.MdcTraceProperties;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.UUID;

@Slf4j
public class OperIdExtractionFilter extends OncePerRequestFilter {

    private final MdcTraceProperties properties;
    private final ObjectMapper objectMapper;

    public OperIdExtractionFilter(MdcTraceProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        byte[] bodyBytes = readRequestBody(request);
        String operId = extractOperIdFromRequestBody(bodyBytes, request.getContentType());
        CachedBodyHttpServletRequest wrappedRequest = new CachedBodyHttpServletRequest(request, bodyBytes);
        
        if (operId != null) {
            wrappedRequest.setAttribute(properties.getRequestAttributeKey(), operId);
            log.debug("Извлечен {} из запроса: {}", properties.getMdcKey(), operId);
        } else {
            log.debug("Не удалось извлечь {} из запроса", properties.getMdcKey());
        }
        
        filterChain.doFilter(wrappedRequest, response);
    }
    
    private byte[] readRequestBody(HttpServletRequest request) throws IOException {
        try (var inputStream = request.getInputStream()) {
            return inputStream.readAllBytes();
        }
    }

    private String extractOperIdFromRequestBody(byte[] bodyBytes, String contentType) {
        try {
            if (contentType == null || !contentType.contains("application/json")) {
                log.debug("Запрос не является JSON: contentType={}", contentType);
                return null;
            }
            
            if (bodyBytes.length == 0) {
                log.debug("Тело запроса пустое");
                return null;
            }
            
            JsonNode jsonNode = objectMapper.readTree(bodyBytes);
            JsonNode operIdNode = jsonNode.get(properties.getJsonFieldName());
            
            if (operIdNode != null && !operIdNode.isNull()) {
                String operIdString = operIdNode.asText();
                try {
                    UUID.fromString(operIdString);
                    return operIdString;
                } catch (IllegalArgumentException e) {
                    log.debug("Невалидный UUID формат: {}", operIdString);
                    return null;
                }
            }
        } catch (Exception e) {
            log.debug("Не удалось извлечь {} из запроса: {}", properties.getMdcKey(), e.getMessage());
        }
        
        return null;
    }
    
    private static class CachedBodyHttpServletRequest extends HttpServletRequestWrapper {
        private final byte[] cachedBody;
        
        public CachedBodyHttpServletRequest(HttpServletRequest request, byte[] cachedBody) {
            super(request);
            this.cachedBody = cachedBody;
        }
        
        @Override
        public ServletInputStream getInputStream() throws IOException {
            return new CachedBodyServletInputStream(cachedBody);
        }
        
        @Override
        public BufferedReader getReader() throws IOException {
            return new BufferedReader(new InputStreamReader(getInputStream(), getCharacterEncoding()));
        }
    }
    
    private static class CachedBodyServletInputStream extends ServletInputStream {
        private final ByteArrayInputStream inputStream;
        
        public CachedBodyServletInputStream(byte[] cachedBody) {
            this.inputStream = new ByteArrayInputStream(cachedBody);
        }
        
        @Override
        public int read() throws IOException {
            return inputStream.read();
        }
        
        @Override
        public boolean isFinished() {
            return inputStream.available() == 0;
        }
        
        @Override
        public boolean isReady() {
            return true;
        }
        
        @Override
        public void setReadListener(ReadListener readListener) {
            throw new UnsupportedOperationException();
        }
    }
}

