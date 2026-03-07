package com.kvk.backend.service.chat;

import com.kvk.backend.model.chat.ChatMessage;
import com.kvk.backend.repository.chat.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;

    public List<ChatMessage> getMessagesForProject(UUID projectId) {
        return chatMessageRepository.findByProject_IdOrderByCreatedAtAsc(projectId);
    }
}
