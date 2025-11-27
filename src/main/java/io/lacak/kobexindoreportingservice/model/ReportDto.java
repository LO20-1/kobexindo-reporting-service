package io.lacak.kobexindoreportingservice.model;

import lombok.Data;

@Data
public class ReportDto {
    private Long id;
    private Long deviceId;
    private String deviceName;
    private String date;
    private String time;
    private String payload;
    private String loadingTime;
    private String loadedTravelTime;
    private String loadedStopTime;
    private String maxLoadedSpeed;
    private String averageLoadedSpeed;
    private String loadedDistance;
    private String dumpingTime;
    private String timeEndDump;
    private String emptyTravelTime;
    private String emptyStopTime;
    private String emptyStopTimeEngineOff;
    private String maxEmptySpeed;
    private String averageEmptySpeed;
    private String emptyDistance;
    private String totalTime;
    private String totalDistance;
    public void setPayload(Double payload) {
        this.payload = String.format("%.2f",payload);
    }
    public void setMaxLoadedSpeed(Double maxLoadedSpeed) {
        this.maxLoadedSpeed = String.format("%.2f",maxLoadedSpeed);
    }

    public void setAverageLoadedSpeed(Double averageLoadedSpeed) {
        this.averageLoadedSpeed = String.format("%.2f",averageLoadedSpeed);
    }

    public void setLoadedDistance(Double loadedDistance) {
        this.loadedDistance = String.format("%.2f",loadedDistance);
    }

    public void setMaxEmptySpeed(Double maxEmptySpeed) {
        this.maxEmptySpeed = String.format("%.2f",maxEmptySpeed);
    }

    public void setAverageEmptySpeed(Double averageEmptySpeed) {
        this.averageEmptySpeed = String.format("%.2f",averageEmptySpeed);
    }

    public void setEmptyDistance(Double emptyDistance) {
        this.emptyDistance = String.format("%.2f",emptyDistance);
    }

    public void setTotalDistance(Double totalDistance) {
        this.totalDistance = String.format("%.2f",totalDistance);
    }
}
