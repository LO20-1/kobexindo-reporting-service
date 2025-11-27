package io.lacak.kobexindoreportingservice.entity;

import java.io.Serializable;
import java.time.Instant;

import io.lacak.kobexindoreportingservice.enums.TripStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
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
@Table(name = "trip")
public class Trip implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "trip_id")
    private Long tripId;

    @Column(name = "device_id")
    private Long deviceId;

    @Column(name = "begin_ts")
    private Instant begin;

    @Column(name = "end_ts")
    private Instant end;

    @Column(name = "duration")
    private Double duration;

    @Column(name = "trip_date")
    private String date;

    @Column(name = "trip_time")
    private String time;

    @Column(name = "trip_status")
    @Enumerated(EnumType.STRING)
    private TripStatus status;

    @Column(name = "travel_time")
    private Double travelTime;

    @Column(name = "payload")
    private Double payload;

    @Column(name = "duration_time")
    private Double durationTime;

    @Column(name = "stop_time")
    private Double stopTime;

    @Column(name = "average_speed")
    private Double averageSpeed;

    @Column(name = "max_speed")
    private Double maxSpeed;

    @Column(name = "mileage")
    private Double mileage;

    @Column(name = "timestamp")
    private Instant timestamp;
    @Column(name = "empty_stop_time_engineoff")
    private Double emptyStopTimeEngineOff;
    @NotNull
    @Column(name = "calc_device_unique", nullable = false, unique = true)
    private String calcDeviceUnique;
}
