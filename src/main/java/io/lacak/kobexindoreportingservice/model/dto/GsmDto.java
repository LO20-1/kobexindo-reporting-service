package io.lacak.kobexindoreportingservice.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GsmDto {
    @JsonProperty("updated")
    private String updated;
    @JsonProperty("signal_level")
    private Integer signalLevel;
    @JsonProperty("network_name")
    private String networkName;
    @JsonProperty("roaming")
    private String roaming;

}
