package com.example.user_management.repository;

import com.example.user_management.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query(value = "SELECT * FROM users u " +
            "WHERE (:email IS NULL OR u.email = :email) " +
            "AND (:name IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
            "AND (:active IS NULL OR u.active = :active)",
            nativeQuery = true)
    List<User> searchUsers(@Param("email") String email,
                           @Param("name") String name,
                           @Param("active") Boolean active);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findByKeycloakSubject(String keycloakSubject);
}