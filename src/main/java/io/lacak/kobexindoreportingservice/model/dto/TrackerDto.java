package io.lacak.kobexindoreportingservice.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TrackerDto implements Serializable {
    private int id;
    private String label;
    private int group_id;
}
