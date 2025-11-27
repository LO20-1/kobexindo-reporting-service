package io.lacak.kobexindoreportingservice.model.request;

import io.lacak.kobexindoreportingservice.enums.RequestType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReportReqRequest {
    private String reportName;
    private List<Long> deviceId;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private RequestType requestType;
}
