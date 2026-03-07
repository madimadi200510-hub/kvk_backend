package com.kvk.backend.repository.chat;

import com.kvk.backend.model.chat.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByProject_IdOrderByCreatedAtAsc(UUID projectId);
}
