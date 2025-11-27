package io.lacak.kobexindoreportingservice.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StateDto implements Serializable {
    @JsonProperty("source_id")
    private Integer sourceId;
    @JsonProperty("gps")
    private GpsDto gps;
    @JsonProperty("connection_status")
    private String connectionStatus;
    @JsonProperty("movement_status")
    private String movementStatus;
    @JsonProperty("last_update")
    private String lastUpdate;
    @JsonProperty("gsm")
    private GsmDto gsm;
    @JsonProperty("battery_level")
    private Integer batteryLevel;
    @JsonProperty("battery_update")
    private String batteryUpdate;
    @JsonProperty("inputs")
    private List<Boolean> inputs;
    @JsonProperty("inputs_update")
    private String inputUpdate;
    @JsonProperty("outputs")
    private List<Boolean> outputs;
    @JsonProperty("outputs_update")
    private String outputsUpdate;
    @JsonProperty("actual_track_update")
    private String actualTrackUpdate;

}
