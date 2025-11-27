package io.lacak.kobexindoreportingservice.config;

import io.lacak.kobexindoreportingservice.integration.mqtt.MessageProcessService;
import io.lacak.kobexindoreportingservice.integration.mqtt.MqttListener;
import lombok.RequiredArgsConstructor;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class MqttConfig {
    private final MqttSourceConfiguration mqttSourceConfiguration;
    private final MessageProcessService messageProcessService;

    @Bean
    MqttListener mqttListener() throws MqttException {
        return MqttListener.builder().options(new MqttConnectOptions())
            .config(mqttSourceConfiguration).messageProcessService(messageProcessService).build();
    }
}
