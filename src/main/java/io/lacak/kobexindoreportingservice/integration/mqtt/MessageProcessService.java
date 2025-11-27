package io.lacak.kobexindoreportingservice.integration.mqtt;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.lacak.kobexindoreportingservice.model.ExcaMessage;
import io.lacak.kobexindoreportingservice.model.TripMessage;
import io.lacak.kobexindoreportingservice.service.ExcaProductionService;
import io.lacak.kobexindoreportingservice.service.TripService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageProcessService {
    private final ExcaProductionService excaProductionService;
    private final TripService tripService;
    private static final String EXCA_FLESPI_ID = "1692282";
    private static final String PLM_FLESPI_ID = "1691972";
    private static final String PLM_OHT_FLESPI_ID = "1698975";

    public void processMessage(String topic, String message) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        if (topic.contains(PLM_FLESPI_ID)) {
            TripMessage tripMessage = mapper.readValue(message, TripMessage.class);
            tripService.injectToDB(tripMessage);
        }

        if (topic.contains(EXCA_FLESPI_ID)) {
            ExcaMessage excaMessage = mapper.readValue(message, ExcaMessage.class);
            excaProductionService.injectToDb(excaMessage);
        }

        if (topic.contains(PLM_OHT_FLESPI_ID)) {
            TripMessage tripMessage = mapper.readValue(message, TripMessage.class);
            tripService.injectTripOht(tripMessage);
        }

    }
}
