package io.lacak.kobexindoreportingservice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Table(name = "movement")
@Entity
public class Movement extends AbstractAuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "begin")
    private LocalDateTime begin;
    @Column(name = "end")
    private LocalDateTime end;
    @Column(name = "movement_duration")
    private double movementDuration;
    @Column(name = "movement_status")
    private String movementStatus;
    @Column(name = "movement_id_flespi", nullable = false, unique = true)
    private int movementIdFlespi;
    @ManyToOne
    @JoinColumn(name = "exca_id", referencedColumnName = "id")
    private ExcaProduction excaProduction;
}
