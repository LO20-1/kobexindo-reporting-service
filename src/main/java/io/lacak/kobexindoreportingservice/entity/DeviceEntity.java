package io.lacak.kobexindoreportingservice.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "device")
@Data
public class DeviceEntity extends AbstractAuditEntity {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "device_name")
    private String deviceName;
    @Column(name = "device_id", nullable = false, unique = true)
    private Long deviceId;
    @ManyToOne
    @JoinColumn(name = "group_id", referencedColumnName = "id")
    private GroupAccess groupAccess;
}
