package com.kvk.backend.auth.repository;

import com.kvk.backend.auth.model.user_role.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {

    Optional<UserRole> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);
}
