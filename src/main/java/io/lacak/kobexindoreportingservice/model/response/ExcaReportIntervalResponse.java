package io.lacak.kobexindoreportingservice.model.response;

import io.lacak.kobexindoreportingservice.util.TimeUtil;
import lombok.Data;

@Data
public class ExcaReportIntervalResponse {
    private String unitNumber;
    private String date;
    private String start;
    private String end;
    private String status;
    private String duration;

    public void setDuration(Double duration) {
        this.duration = TimeUtil.convertFromSeconds(duration);
    }
}
