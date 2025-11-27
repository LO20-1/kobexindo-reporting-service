package io.lacak.kobexindoreportingservice.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZoneResponse implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String label;
}
