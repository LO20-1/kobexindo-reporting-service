package io.lacak.kobexindoreportingservice.entity;

import io.lacak.kobexindoreportingservice.entity.AbstractAuditEntity;
import io.lacak.kobexindoreportingservice.enums.RequestType;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "report_request")
@Data
public class ReportRequestEntity extends AbstractAuditEntity {
    private static final long seralVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "report_name", nullable = false)
    private String reportName;
    @Column(name = "start_date", nullable = false)
    private String startDate;
    @Column(name = "end_date", nullable = false)
    private String endDate;
    @Column(name = "start_time", nullable = false)
    private String startTime;
    @Column(name = "end_time", nullable = false)
    private String endTime;
    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;
    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false)
    private RequestType requestType;
    @Column(name = "flespi_sync_status")
    private Boolean flespiSyncStatus;
}
