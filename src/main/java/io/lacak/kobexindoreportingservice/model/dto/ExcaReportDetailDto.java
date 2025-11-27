package io.lacak.kobexindoreportingservice.model.dto;

import lombok.Data;

@Data
public class ExcaReportDetailDto {
    private String unitNumber;
    private String date;
    private Double totalEngineHour;
    private Double inMovementDuration;
    private Double inMovementPercentage;
    private Double idlingDuration;
    private Double idlingPercentage;
    private String engineStartTime;
    private String engineStartLocation;
    private String engineStopTime;
    private String engineStopLocation;
}
