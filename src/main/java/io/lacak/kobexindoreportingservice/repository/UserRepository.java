package io.lacak.kobexindoreportingservice.repository;

import io.lacak.kobexindoreportingservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    @Modifying
    @Query(value = "DELETE FROM User u WHERE u.id = :id")
    void deleteUser(Long id);
}
