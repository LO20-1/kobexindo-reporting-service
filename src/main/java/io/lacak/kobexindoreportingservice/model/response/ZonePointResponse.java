package io.lacak.kobexindoreportingservice.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZonePointResponse implements Serializable {
    private static final long serialVersionUID = 1L;
    private double lat;
    private double lng;
}
