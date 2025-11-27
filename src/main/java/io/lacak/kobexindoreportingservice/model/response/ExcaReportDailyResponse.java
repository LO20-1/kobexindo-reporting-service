package io.lacak.kobexindoreportingservice.model.response;

import io.lacak.kobexindoreportingservice.util.TimeUtil;
import lombok.Data;

@Data
public class ExcaReportDailyResponse {
    private String unitNumber;
    private String date;
    private String totalEngineHour;
    private String inMovementDuration;
    private String inMovementPercentage;
    private String idlingDuration;
    private String idlingPercentage;
    private String averageInterval;

    public void setAverageInterval(Double averageInterval) {
        this.averageInterval = TimeUtil.convertFromSeconds(averageInterval);
    }

    public void setTotalEngineHour(Double totalEngineHour) {
        this.totalEngineHour = TimeUtil.convertFromSeconds(totalEngineHour);
    }

    public void setInMovementDuration(Double inMovementDuration) {
        this.inMovementDuration = TimeUtil.convertFromSeconds(inMovementDuration);
    }

    public void setInMovementPercentage(Double inMovementPercentage) {
        this.inMovementPercentage = String.format("%.2f",inMovementPercentage);
    }

    public void setIdlingDuration(Double idlingDuration) {
        this.idlingDuration = TimeUtil.convertFromSeconds(idlingDuration);
    }

    public void setIdlingPercentage(Double idlingPercentage) {
        this.idlingPercentage = String.format("%.2f",idlingPercentage);
    }
}
