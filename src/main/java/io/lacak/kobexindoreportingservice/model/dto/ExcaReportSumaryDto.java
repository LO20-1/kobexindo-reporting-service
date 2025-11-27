package io.lacak.kobexindoreportingservice.model.dto;

import lombok.Data;

@Data
public class ExcaReportSumaryDto {
    private String unitNumber;
    private Double totalEngineHour;
    private Double inMovement;
    private Double idling;
    private Double averageInterval;
    private Integer intervals;
}
