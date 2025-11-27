package io.lacak.kobexindoreportingservice.config.prop;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.lacak")
@Data
public class LacakProperties {
    private String endPoint;
    private String hash;
}
