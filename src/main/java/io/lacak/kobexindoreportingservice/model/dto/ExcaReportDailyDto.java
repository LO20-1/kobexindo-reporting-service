package io.lacak.kobexindoreportingservice.model.dto;

import lombok.Data;

@Data
public class ExcaReportDailyDto {
    private String unitNumber;
    private String date;
    private Double totalEngineHour;
    private Double inMovementDuration;
    private Double inMovementPercentage;
    private Double idlingDuration;
    private Double idlingPercentage;
    private Double averageInterval;
}
