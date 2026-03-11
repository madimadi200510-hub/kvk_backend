package com.kvk.backend.auth.repository;

import com.kvk.backend.auth.model.user.UserCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserCardRepository extends JpaRepository<UserCard, UUID> {
    List<UserCard> findByUser_IdOrderByCreatedAtDesc(UUID userId);
}
