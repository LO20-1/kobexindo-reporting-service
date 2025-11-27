package io.lacak.kobexindoreportingservice.repository;

import io.lacak.kobexindoreportingservice.entity.ExcaProduction;
import io.lacak.kobexindoreportingservice.entity.Movement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface MovementRepository extends JpaRepository<Movement, Long> {
    @Modifying
    @Query(value = "INSERT INTO movement (begin,end,movement_duration,movement_status,movement_id_flespi,exca_id,created_date,created_by,last_modified_by,last_modified_date) " +
        "VALUES " +
            "(:#{#movement.begin},:#{#movement.end},:#{#movement.movementDuration},:#{#movement.movementStatus},:#{#movement.movementIdFlespi},:#{#movement.excaProduction.id},now(),'SYSTEM','SYSTEM',now()) " +
        "ON DUPLICATE KEY UPDATE " +
        "begin=:#{#movement.begin}," +
        "end=:#{#movement.end}," +
        "movement_duration=:#{#movement.movementDuration}," +
        "movement_status=:#{#movement.movementStatus}," +
        "movement_id_flespi=:#{#movement.movementIdFlespi}," +
        "exca_id=:#{#movement.excaProduction.id}," +
        "created_by='SYSTEM'," +
        "last_modified_by='SYSTEM'," +
        "last_modified_date=now()", nativeQuery = true)
    void injectToDb(Movement movement);

    @Query(value = "SELECT m FROM Movement m WHERE m.excaProduction = :excaProd")
    List<Movement> findByExcaProduction(ExcaProduction excaProd);

    @Query(value = "SELECT SUM(m.movementDuration) FROM Movement m WHERE m.excaProduction.id = :#{#excaProd.id} AND m.movementStatus = 'Active'")
    Double getMovementDto(ExcaProduction excaProd);

    @Modifying
    @Query(value = "DELETE FROM Movement m WHERE m.excaProduction = :excaProd AND m.movementIdFlespi NOT IN :movementFlespiIds")
    void deleteMovementNotInId(ExcaProduction excaProd, List<Integer> movementFlespiIds);
}
