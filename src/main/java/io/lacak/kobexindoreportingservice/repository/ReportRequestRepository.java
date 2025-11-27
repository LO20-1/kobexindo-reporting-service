package io.lacak.kobexindoreportingservice.repository;

import io.lacak.kobexindoreportingservice.entity.ReportRequestEntity;
import io.lacak.kobexindoreportingservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface ReportRequestRepository extends JpaRepository<ReportRequestEntity, Long> {
    @Query(value = "SELECT re FROM ReportRequestEntity re WHERE re.user = :user ORDER BY re.lastModifiedDate DESC")
    List<ReportRequestEntity> findAllByUserOrderBy(User user);

    @Query(value = "SELECT re FROM ReportRequestEntity re WHERE re.createdDate <= :dateTime")
    List<ReportRequestEntity> findAllBeforeDateTime(LocalDateTime dateTime);

    @Query(value = "SELECT re FROM ReportRequestEntity re WHERE re.id = :id AND re.user = :user")
    Optional<ReportRequestEntity> findByIdAndUser(Long id, User user);
}
