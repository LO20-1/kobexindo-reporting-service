package io.lacak.kobexindoreportingservice.repository;

import io.lacak.kobexindoreportingservice.entity.DeviceEntity;
import io.lacak.kobexindoreportingservice.entity.ExcaProduction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface ExcaProductionRepository extends JpaRepository<ExcaProduction, Long> {
    @Modifying
    @Query(value = "INSERT INTO exca_prod (begin,end,duration,engine_status,start_lat,start_lon,stop_lat,stop_lon,exca_id_flespi,device_id,created_date,created_by,last_modified_by,last_modified_date,calc_device_unique) " +
        "VALUES " +
            "(:#{#exca.begin},:#{#exca.end},:#{#exca.duration},:#{#exca.engineStatus},:#{#exca.startLat},:#{#exca.startLon},:#{#exca.stopLat},:#{#exca.stopLon},:#{#exca.excaIdFlespi},:#{#exca.device.id},now(),'SYSTEM','SYSTEM',now(),concat(:#{#exca.excaIdFlespi},'-',:#{#exca.device.id})) " +
        "ON DUPLICATE KEY UPDATE " +
            "begin=:#{#exca.begin}," +
            "end=:#{#exca.end}," +
            "duration=:#{#exca.duration}," +
            "engine_status=:#{#exca.engineStatus}," +
            "start_lat=:#{#exca.startLat}," +
            "start_lon=:#{#exca.startLon}," +
            "stop_lat=:#{#exca.stopLat}," +
            "stop_lon=:#{#exca.stopLon}," +
            "exca_id_flespi=:#{#exca.excaIdFlespi}," +
            "device_id=:#{#exca.device.id}," +
            "created_by='SYSTEM'," +
            "last_modified_by='SYSTEM'," +
            "last_modified_date=now()," +
            "calc_device_unique= concat(:#{#exca.excaIdFlespi},'-',:#{#exca.device.id})",nativeQuery = true)
    void injectToExcaProd(ExcaProduction exca);
    @Query(value = "SELECT ep FROM ExcaProduction ep WHERE ep.excaIdFlespi = :idFlespi and ep.device = :device")
    Optional<ExcaProduction> findByExcaIdFlespi(Integer idFlespi, DeviceEntity device);

    @Query(value = "SELECT ep FROM ExcaProduction ep " +
        "WHERE (ep.begin >= :startDateTime AND ep.end <= :endDateTime) " +
        "AND ep.device.id = :deviceId ORDER BY ep.begin ASC")
    List<ExcaProduction> findByReportRequestAndId(LocalDateTime startDateTime, LocalDateTime endDateTime, Long deviceId);
}
