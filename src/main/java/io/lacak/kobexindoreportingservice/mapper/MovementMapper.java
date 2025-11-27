package io.lacak.kobexindoreportingservice.mapper;

import io.lacak.kobexindoreportingservice.entity.Movement;
import io.lacak.kobexindoreportingservice.model.MovementMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
public interface MovementMapper {
    @Mapping(source = "begin", target = "begin", qualifiedByName = "convertEpochToLocalDateTime")
    @Mapping(source = "end", target = "end", qualifiedByName = "convertEpochToLocalDateTime")
    @Mapping(source = "id", target = "movementIdFlespi")
    @Mapping(source = "movementDuration", target = "movementDuration")
    @Mapping(source = "movementStatus", target = "movementStatus")
    Movement convertToMovement(MovementMessage movementMessage);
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
