package io.lacak.kobexindoreportingservice.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BoundsDto {
    @JsonProperty("nw")
    private LatLonDto nw;
    @JsonProperty("se")
    private LatLonDto se;
}
