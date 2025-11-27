package io.lacak.kobexindoreportingservice.integration.mqtt;

import io.lacak.kobexindoreportingservice.config.MqttSourceConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;

@Slf4j
public class MqttListener {
    private static final long DISCONNECT_TIMEOUT_MS = 3000;
    private final MqttAsyncClient mqttClient1;
    private final MqttAsyncClient mqttClient2;
    private final MqttAsyncClient mqttClient3;
    private final MqttConnectOptions options;
    private final MqttSourceConfiguration config;
    private final MessageProcessService messageProcessService;

    public MqttListener(MqttAsyncClient mqttClient1, MqttAsyncClient mqttClient2,
        MqttAsyncClient mqttClient3, MqttConnectOptions options,
        MqttSourceConfiguration config, MessageProcessService messageProcessService){
        this.mqttClient1 = mqttClient1;
        this.mqttClient2 = mqttClient2;
        this.mqttClient3 = mqttClient3;
        this.options = options;
        this.config = config;
        this.messageProcessService = messageProcessService;

        this.mqttClient1.setCallback(
            new MqttCallbackHandler(this.mqttClient1, this.config.getTopicExca(), this.messageProcessService));
        this.mqttClient2.setCallback(
            new MqttCallbackHandler(this.mqttClient2, this.config.getTopicPlm(), this.messageProcessService));
        this.mqttClient3.setCallback(
            new MqttCallbackHandler(this.mqttClient3, this.config.getTopicPlmOht(), this.messageProcessService));
        this.start();
    }

    public void start()  {
        log.info("Starting MQTT listener '{}'", options.getUserName());
        try {
            mqttClient1.connect(options);
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
        try {
            mqttClient2.connect(options);
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
        try {
            mqttClient3.connect(options);
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private MqttAsyncClient mqttClient1;
        private MqttAsyncClient mqttClient2;
        private MqttAsyncClient mqttClient3;
        private MqttConnectOptions options;
        private MqttSourceConfiguration config;
        private MessageProcessService messageProcessService;

        public Builder options(MqttConnectOptions options) {
            this.options = options;
            return this;
        }

        public Builder config(MqttSourceConfiguration config) {
            this.config = config;
            return this;
        }

        public Builder messageProcessService(MessageProcessService messageProcessService) {
            this.messageProcessService = messageProcessService;
            return this;
        }

        public MqttListener build() throws MqttException {
            String clientId1 = config.getClientId()+"-EXCA";
            String clientId2 = config.getClientId()+"-PLM";
            String clientId3 = config.getClientId()+"-PLM-OHT";
            this.mqttClient1 = new MqttAsyncClient(config.getBrokerUrl(), clientId1);
            log.info("Client ID: {}", mqttClient1.getClientId());
            this.mqttClient2 = new MqttAsyncClient(config.getBrokerUrl(), clientId2);
            log.info("Client ID: {}", mqttClient2.getClientId());
            this.mqttClient3 = new MqttAsyncClient(config.getBrokerUrl(), clientId3);
            log.info("Client ID: {}", mqttClient3.getClientId());

            this.options.setUserName(config.getUsername());
            this.options.setPassword(config.getPassword().toCharArray());
            this.options.setCleanSession(true);
            this.options.setAutomaticReconnect(true);
            return new MqttListener(mqttClient1, mqttClient2, mqttClient3, options, config, messageProcessService);
        }
    }

    public void stop() {
        log.info("Stopping MQTT listener '{}'", options.getUserName());
        try {
            mqttClient1.disconnect(DISCONNECT_TIMEOUT_MS);
        } catch (MqttException e) {
            log.warn("Caught exception on disconnect: {}", e.getMessage());
        }
    }
}
