package io.lacak.kobexindoreportingservice.entity;

import io.lacak.kobexindoreportingservice.entity.AbstractAuditEntity;
import io.lacak.kobexindoreportingservice.entity.DeviceEntity;
import io.lacak.kobexindoreportingservice.entity.ReportRequestEntity;
import jakarta.persistence.*;
import lombok.Data;
@Entity
@Table(name = "report_to_device")
@Data
public class ReportToDeviceEntity extends AbstractAuditEntity {
    private static final long seralVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "device_id", referencedColumnName = "id")
    private DeviceEntity deviceEntity;
    @ManyToOne
    @JoinColumn(name = "report_req_id", referencedColumnName = "id")
    private ReportRequestEntity reportRequestEntity;
}
