package io.lacak.kobexindoreportingservice.mapper;

import io.lacak.kobexindoreportingservice.entity.ExcaProduction;
import io.lacak.kobexindoreportingservice.model.ExcaMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
public interface ExcaProductionMapper {
    @Mapping(source = "begin", target = "begin",qualifiedByName = "convertEpochToLocalDateTime")
    @Mapping(source = "end", target = "end",qualifiedByName = "convertEpochToLocalDateTime")
    @Mapping(source = "duration", target = "duration")
    @Mapping(source = "engineStatus", target = "engineStatus")
    @Mapping(source = "startLat", target = "startLat")
    @Mapping(source = "startLon", target = "startLon")
    @Mapping(source = "stopLat", target = "stopLat")
    @Mapping(source = "stopLon", target = "stopLon")
    @Mapping(source = "id", target = "excaIdFlespi")
    ExcaProduction mapExcaProduction(ExcaMessage excaMessage);
    @Named("convertEpochToLocalDateTime")
    public static LocalDateTime convertEpochToLocalDateTime(Double epochTime) {
        LocalDateTime result = null;
        if (epochTime != null){
            Instant instant = Instant.ofEpochSecond(epochTime.longValue());
            result = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
        }
        return result.plusHours(7);
    }
}
