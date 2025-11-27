package io.lacak.kobexindoreportingservice.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@Setter
@Getter
@Table(name ="report")
public class Report implements Serializable{
    
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id")
    private Long deviceId;

    @Column(name = "report_date")
    private String date;

    @Column(name = "report_time")
    private String time;

    @Column(name = "payload")
    private Double payload;

    @Column(name = "loading_time")
    private String loadingTime;

    @Column(name = "loading_travel_time")
    private String loadingTravelTime;

    @Column(name = "loading_stop_time")
    private String loadingStopTime;

    @Column(name = "max_loaded_speed")
    private Double maxLoadedSpeed;

    @Column(name = "average_loaded_speed")
    private Double averageLoadedSpeed;

    @Column(name = "loaded_distance")
    private Double loadedDistance;

    @Column(name = "dumping_time")
    private String dumpingTime;
    @Column(name = "time_end_dump")
    private String timeEndDump;

    @Column(name = "empty_travel_time")
    private String emptyTravelTime;

    @Column(name = "empty_stop_time")
    private String emptyStopTime;

    @Column(name = "max_empty_speed")
    private Double maxEmptySpeed;

    @Column(name = "average_empty_speed")
    private Double averageEmptySpeed;

    @Column(name = "empty_distance")
    private Double emptyDistance;

    @Column(name = "total_time")
    private String totalTime;

    @Column(name = "total_distance")
    private Double totalDistance;
    @Column(name = "report_id", unique = true)
    private String reportId;
    @Column(name = "empty_stop_time_engineoff")
    private String emptyStopTimeEngineOff;
}
