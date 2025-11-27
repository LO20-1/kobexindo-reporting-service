package io.lacak.kobexindoreportingservice.repository;

import io.lacak.kobexindoreportingservice.entity.GroupAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional
public interface GroupAccessRepository extends JpaRepository<GroupAccess, Long> {
    @Modifying
    @Query(value = "INSERT INTO group_access (name,group_id_flespi,created_date,created_by,last_modified_by,last_modified_date) " +
        "VALUES (:groupName,:groupId,now(),'system','system',now()) " +
        "ON DUPLICATE KEY UPDATE " +
        "name=:groupName,group_id_flespi=:groupId", nativeQuery = true)
    void insertOnKeyUpdate(@Param("groupId") Long groupId,
        @Param("groupName") String groupName);

    Optional<GroupAccess> findBygroupIdFlespi(Long groupId);
}
