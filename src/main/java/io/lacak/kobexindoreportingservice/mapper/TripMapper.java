package io.lacak.kobexindoreportingservice.mapper;

import java.time.Instant;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import io.lacak.kobexindoreportingservice.enums.TripStatus;
import io.lacak.kobexindoreportingservice.entity.Trip;
import io.lacak.kobexindoreportingservice.model.TripMessage;

@Mapper(componentModel = "spring")
public interface TripMapper {

    @Mapping(source ="id", target = "tripId")
    @Mapping(source ="deviceId", target = "deviceId")
    @Mapping(source ="begin", target = "begin")
    @Mapping(source ="end", target = "end")
    @Mapping(source ="duration", target = "duration")
    @Mapping(source ="date", target = "date")
    @Mapping(source ="time", target = "time")
    @Mapping(source ="status", target = "status")
    @Mapping(source ="travelTime", target = "travelTime")
    @Mapping(source ="payload", target = "payload")
    @Mapping(source ="durationTime", target = "durationTime")
    @Mapping(source ="stopTime", target = "stopTime")
    @Mapping(source ="averageSpeed", target = "averageSpeed")
    @Mapping(source ="maxSpeed", target = "maxSpeed")
    @Mapping(source ="mileage", target = "mileage")
    @Mapping(source ="timestamp", target = "timestamp")
    @Mapping(source = "emptyStopTimeEngineOff", target = "emptyStopTimeEngineOff")
    Trip mapTripMessageToTrip(TripMessage tripMessage);

    default TripStatus map(String status) {
        return TripStatus.of(status);
    }

    default Instant map(Long timestamp){
        return Instant.ofEpochMilli(timestamp);
    }
}
