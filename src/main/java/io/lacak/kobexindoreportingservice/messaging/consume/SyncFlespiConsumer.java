package io.lacak.kobexindoreportingservice.messaging.consume;

import io.lacak.kobexindoreportingservice.messaging.config.JmsConfig;
import io.lacak.kobexindoreportingservice.service.ReportFromFlespiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class SyncFlespiConsumer {
    private final ReportFromFlespiService reportFromFlespiService;
    @JmsListener(destination = JmsConfig.ALERT_MESSAGE_TOPIC, containerFactory = "containerFactory")
    public void receiveMessage(Long message) {
        reportFromFlespiService.syncIntervalFlespi(message);
        log.info("Success sync interval flespi with report request id : {}",message);
    }
}
