package io.lacak.kobexindoreportingservice.config.prop;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.gsheet")
@Data
public class GsheetProperties {
    private String id;
}
