package io.lacak.kobexindoreportingservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

@Configuration
@ConfigurationProperties(prefix = "app.source.mqtt")
@Getter
@Setter
public class MqttSourceConfiguration {

    private String brokerUrl;
    private String clientId;
    private String topicExca;
    private String topicPlm;
    private String topicPlmOht;
    private String username;
    private String password;

}
