package io.lacak.kobexindoreportingservice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "exca_prod")
public class ExcaProduction extends AbstractAuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "begin")
    private LocalDateTime begin;
    @Column(name = "end")
    private LocalDateTime end;
    @Column(name = "duration")
    private double duration;
    @Column(name = "engine_status")
    private String engineStatus;
    @Column(name = "start_lat")
    private double startLat;
    @Column(name = "start_lon")
    private double startLon;
    @Column(name = "stop_lat")
    private double stopLat;
    @Column(name = "stop_lon")
    private double stopLon;
    @Column(name = "exca_id_flespi")
    private Integer excaIdFlespi;
    @ManyToOne
    @JoinColumn(name = "device_id", referencedColumnName = "id")
    private DeviceEntity device;
    @Column(name = "calc_device_unique", unique = true, nullable = false)
    private String calcDeviceUnique;
}
