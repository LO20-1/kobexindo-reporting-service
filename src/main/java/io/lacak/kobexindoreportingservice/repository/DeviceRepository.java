package io.lacak.kobexindoreportingservice.repository;

import io.lacak.kobexindoreportingservice.entity.DeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface DeviceRepository extends JpaRepository<DeviceEntity, Long> {
    @Modifying
    @Query(
        value = "INSERT INTO device (device_name,device_id,group_id,created_date,created_by,last_modified_by,last_modified_date) "
            + "VALUES (:deviceName,:deviceId,:groupId,now(),'system','system',now()) "
            + "ON DUPLICATE KEY UPDATE "
            + "device_name=:deviceName,device_id=:deviceId,group_id=:groupId",
        nativeQuery = true)
    void insertOnKeyUpdate(@Param("deviceName") String deviceName, @Param("deviceId") Long deviceId,
        @Param("groupId") Long groupId);

    Optional<DeviceEntity> findByDeviceId(Long deviceId);

    @Query(value = "SELECT de FROM DeviceEntity de WHERE de.groupAccess.name = :groupName")
    List<DeviceEntity> findByGroupAccess(String groupName);
}
