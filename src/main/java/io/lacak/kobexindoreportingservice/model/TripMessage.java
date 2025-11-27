package io.lacak.kobexindoreportingservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TripMessage {

    private Long id;
    private Long deviceId;
    private String deviceName;
    private Long begin;
    private Long end;
    private Double duration;
    private String date;
    private String time;
    private String status;
    private Double travelTime;
    private Double payload;
    private Double durationTime;
    private Double stopTime;
    private Double averageSpeed;
    private Double maxSpeed;
    private Double mileage;
    private Long timestamp;
    private Long groupId;
    private String groupName;
    private Boolean activeStatus;
    private Double emptyStopTimeEngineOff;
}
