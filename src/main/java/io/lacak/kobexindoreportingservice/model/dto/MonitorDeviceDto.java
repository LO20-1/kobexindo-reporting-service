package io.lacak.kobexindoreportingservice.model.dto;

import lombok.Data;

@Data

public class MonitorDeviceDto {
    private String deviceName;
    private Integer sourceId;
    private String gpsUpdated;
    private Integer gpsSignalLevel;
    private Double gpsLocLat;
    private Double gpsLocLon;
    private Integer gpsHeading;
    private Integer gpsSpeed;
    private Integer gpsAlt;
    private String connectionStatus;
    private String movementStatus;
    private String lastUpdate;
    private String gsmUpdated;
    private Integer gsmSignalLevel;
    private String gsmNetworkName;
    private String gsmRoaming;
    private Integer batteryLevel;
    private String batteryUpdate;
    private String inputs;
    private String inputUpdate;
    private String outputs;
    private String outputsUpdate;
    private String actualTrackUpdate;
}
