package io.lacak.kobexindoreportingservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class MovementMessage {
    private String movementStatus;
    private double begin;
    private double end;
    private double movementDuration;
    private int id;
}
