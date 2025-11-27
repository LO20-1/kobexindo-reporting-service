package io.lacak.kobexindoreportingservice.repository;

import io.lacak.kobexindoreportingservice.entity.DeviceEntity;
import io.lacak.kobexindoreportingservice.entity.ReportToDeviceEntity;
import io.lacak.kobexindoreportingservice.entity.ReportRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface ReportToDeviceRepository extends JpaRepository<ReportToDeviceEntity, Long> {
    @Query(value = "SELECT rtd FROM ReportToDeviceEntity rtd WHERE rtd.reportRequestEntity = :entity")
    List<ReportToDeviceEntity> findByReportRequest(ReportRequestEntity entity);

    @Modifying
    @Query(value = "DELETE FROM ReportToDeviceEntity rtd WHERE rtd.reportRequestEntity = :reportRequestEntity AND rtd.deviceEntity.id NOT IN :deviceId")
    void deleteNotInId(ReportRequestEntity reportRequestEntity, List<Long> deviceId);

    @Query(value = "SELECT rtd FROM ReportToDeviceEntity rtd WHERE rtd.reportRequestEntity = :entity AND rtd.deviceEntity.id = :deviceId")
    Optional<ReportToDeviceEntity> findByDeviceAndReportRequest(Long deviceId, ReportRequestEntity entity);

    @Modifying
    @Query(value = "DELETE FROM ReportToDeviceEntity rtd WHERE rtd.reportRequestEntity = :reportRequestEntity")
    void deleteByReportRequestEntity(ReportRequestEntity reportRequestEntity);
}
