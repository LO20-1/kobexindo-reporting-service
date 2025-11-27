package io.lacak.kobexindoreportingservice.integration.mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.lacak.kobexindoreportingservice.config.MqttSourceConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;

import java.nio.charset.StandardCharsets;

@Slf4j
public class MqttCallbackHandler implements MqttCallbackExtended {
    private static final long DISCONNECT_TIMEOUT_MS = 3000;
    private final MqttAsyncClient client;
    private final String topic;
    private final MessageProcessService messageProcessService;

    public MqttCallbackHandler(MqttAsyncClient mqttClient, String topic,
        MessageProcessService messageProcessService) {
        this.client = mqttClient;
        this.topic = topic;
        this.messageProcessService = messageProcessService;
    }

    @Override
    public void connectionLost(Throwable cause) {
        log.warn("Connection lost: {}", cause.getMessage());
    }

    @Override
    public void messageArrived(String topic, MqttMessage mqttMessage) throws Exception {
        String getMessage = new String(mqttMessage.getPayload(), StandardCharsets.US_ASCII);
        messageProcessService.processMessage(topic,getMessage);
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {

    }

    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        //Check if connection condition true will be disconnected
        if (reconnect) {
            try {
                client.disconnect(DISCONNECT_TIMEOUT_MS);
            } catch (MqttException e) {
                log.warn("Caught exception on disconnect: {}", e.getMessage());
            }
        }

        try {
            client.subscribe(topic, 1);
            log.info("Connected to '{}', subscribing to MQTT topic '{}'", serverURI, topic);
        } catch (MqttException e) {
            log.error("Caught exception while subscribing!");
            System.out.println(e);
        }
    }
}
