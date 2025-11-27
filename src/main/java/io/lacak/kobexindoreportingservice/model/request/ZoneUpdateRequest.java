package io.lacak.kobexindoreportingservice.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.lacak.kobexindoreportingservice.model.dto.ZoneDto;
import lombok.Data;

@Data
public class ZoneUpdateRequest {
    @JsonProperty("zone")
    private ZoneDto zone;
    @JsonProperty("hash")
    private String hash;
}
