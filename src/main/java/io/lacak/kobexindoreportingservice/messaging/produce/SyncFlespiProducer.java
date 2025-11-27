package io.lacak.kobexindoreportingservice.messaging.produce;

import io.lacak.kobexindoreportingservice.messaging.config.JmsConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@RequiredArgsConstructor
public class SyncFlespiProducer {
    private final JmsTemplate jmsTemplate;

    public void send(Long message) {
        jmsTemplate.convertAndSend(JmsConfig.ALERT_MESSAGE_TOPIC, message);
        log.trace("Published message with id: {} to topic -> {}", message,
            JmsConfig.ALERT_MESSAGE_TOPIC);
    }
}
