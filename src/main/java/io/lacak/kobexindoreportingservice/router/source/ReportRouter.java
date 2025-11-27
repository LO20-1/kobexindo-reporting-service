package io.lacak.kobexindoreportingservice.router.source;

import java.util.UUID;

import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.jackson.JacksonDataFormat;
import org.springframework.stereotype.Component;

import io.lacak.kobexindoreportingservice.config.MqttSourceConfiguration;
import io.lacak.kobexindoreportingservice.model.TripMessage;
import io.lacak.kobexindoreportingservice.service.TripService;
import lombok.RequiredArgsConstructor;

//@Component
@RequiredArgsConstructor
public class ReportRouter extends RouteBuilder {

    private static final String CAMEL_ROUTE_ID = "source-mqtt-report-message-router";
    private static final String CAMEL_PAHO_URL_STRING = "paho-mqtt5:%s?brokerUrl=%s&clientId=%s&userName=%s&password=%s";

    private final MqttSourceConfiguration properties;

    private JacksonDataFormat tripDataFormat = new JacksonDataFormat(TripMessage.class);

    @Override
    public void configure() throws Exception {
        String clientId = properties.getClientId() + UUID.randomUUID().toString();
        String fromUri = String.format(
                CAMEL_PAHO_URL_STRING,
                properties.getTopicPlm(),
                properties.getBrokerUrl(),
                clientId,
                properties.getUsername(),
                properties.getPassword());

        from(fromUri)
            .routeId(CAMEL_ROUTE_ID)
            .unmarshal().json()
            .marshal().json()
            .log(LoggingLevel.INFO, "Source message ${body}")
            .unmarshal(tripDataFormat)
            .bean(TripService.class, "injectToDB(${body})")
            .toString();
    }

}
