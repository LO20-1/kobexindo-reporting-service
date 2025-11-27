package io.lacak.kobexindoreportingservice.config;

import io.lacak.client.FlespiClient;
import io.lacak.config.FlespiConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class FlespiSdkConfig {
    private final MqttSourceConfiguration mqttSourceConfiguration;

    @Bean
    public FlespiConfig flespiConfig() {
        return new FlespiConfig(mqttSourceConfiguration.getUsername());
    }

    @Bean
    FlespiClient flespiClient() {
        return new FlespiClient(flespiConfig());
    }
}
