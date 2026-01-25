package ru.globus.mdc.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "mdc.trace")
public class MdcTraceProperties {

    private String mdcKey = "operId";
    
    private String requestAttributeKey = "operId";
    
    private String jsonFieldName = "operId";
    
    private boolean enableTempId = true;
    
    private String tempIdPrefix = "temp-";
    
    private int tempIdLength = 8;
}

