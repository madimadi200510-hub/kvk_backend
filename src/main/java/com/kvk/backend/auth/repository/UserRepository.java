package com.kvk.backend.auth.repository;

import com.kvk.backend.auth.model.role.Role;
import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.model.user.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByUserRole_Role(Role role);

    List<User> findByUserRole_RoleAndStatus(Role role, UserStatus status);
}
