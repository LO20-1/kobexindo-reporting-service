package io.lacak.kobexindoreportingservice.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GpsDto {
    @JsonProperty("updated")
    private String updated;
    @JsonProperty("signal_level")
    private Integer signalLevel;
    @JsonProperty("location")
    private LocationDto location;
    @JsonProperty("heading")
    private Integer heading;
    @JsonProperty("speed")
    private Integer speed;
    @JsonProperty("alt")
    private Integer alt;

}
