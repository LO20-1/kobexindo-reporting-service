package io.lacak.kobexindoreportingservice.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZoneDto implements Serializable {
    @JsonProperty("id")
    private Long id;
    @JsonProperty("label")
    private String label;
    @JsonProperty("address")
    private String address;
    @JsonProperty("color")
    private String color;
    @JsonProperty("tags")
    private List<Integer> tags;
    @JsonProperty("radius")
    private Integer radius;
    @JsonProperty("center")
    private LatLonDto center;
    @JsonProperty("type")
    private String type;
//    @JsonProperty("bounds")
//    private BoundsDto bounds;
}
