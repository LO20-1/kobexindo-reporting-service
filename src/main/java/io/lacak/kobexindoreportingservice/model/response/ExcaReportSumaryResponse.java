package io.lacak.kobexindoreportingservice.model.response;

import io.lacak.kobexindoreportingservice.util.TimeUtil;
import lombok.Data;

@Data
public class ExcaReportSumaryResponse {
    private String unitNumber;
    private String totalEngineHour;
    private String inMovement;
    private String idling;
    private String averageInterval;
    private Integer intervals;
    public void setAverageInterval(Double averageInterval) {
        this.averageInterval = TimeUtil.convertFromSeconds(averageInterval);
    }

    public void setTotalEngineHour(Double totalEngineHour) {
        this.totalEngineHour = TimeUtil.convertFromSeconds(totalEngineHour);
    }

    public void setInMovement(Double inMovementDuration) {
        this.inMovement = TimeUtil.convertFromSeconds(inMovementDuration);
    }

    public void setIdling(Double idlingDuration) {
        this.idling = TimeUtil.convertFromSeconds(idlingDuration);
    }
}
