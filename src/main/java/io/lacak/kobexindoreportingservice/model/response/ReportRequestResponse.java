package io.lacak.kobexindoreportingservice.model.response;

import io.lacak.kobexindoreportingservice.enums.RequestType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReportRequestResponse {
    private Long id;
    private String reportName;
    private List<DeviceResponse> deviceList;
    private String startDate;
    private String endDate;
    private String startTime;
    private String endTime;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
    private RequestType requestType;
    private Boolean flespiSyncStatus;

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate.plusHours(7);
    }

    public void setLastModifiedDate(LocalDateTime lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate.plusHours(7);
    }
}
