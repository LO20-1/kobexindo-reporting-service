package io.lacak.kobexindoreportingservice.model.dto;

import lombok.Data;

@Data
public class ExcaReportIntervalDto {
    private String unitNumber;
    private String date;
    private String start;
    private String end;
    private String status;
    private Double duration;
}
