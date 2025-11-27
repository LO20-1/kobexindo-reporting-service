package io.lacak.kobexindoreportingservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ExcaMessage {
    private double begin;
    private double end;
    private double duration;
    private String engineStatus;
    private double startLat;
    private double startLon;
    private double stopLat;
    private double stopLon;
    private List<MovementMessage> movement;
    private double timestamp;

    public int id;
    private Long deviceId;
    private String deviceName;
    private Long groupId;
    private String groupName;
    private Boolean activeStatus;
}
