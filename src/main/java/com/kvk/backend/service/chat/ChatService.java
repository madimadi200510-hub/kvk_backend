package com.kvk.backend.service.chat;

import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.dto.chat.ChatMessageDto;
import com.kvk.backend.dto.chat.ChatSendRequestDto;
import com.kvk.backend.model.chat.ChatMessage;
import com.kvk.backend.model.chat.ChatSenderRole;
import com.kvk.backend.model.project.Project;
import com.kvk.backend.repository.chat.ChatMessageRepository;
import com.kvk.backend.repository.project.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ChatMessageDto> getMessagesForProject(UUID projectId) {
        return chatMessageRepository.findByProject_IdOrderByCreatedAtAsc(projectId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public ChatMessageDto sendMessage(UUID projectId, ChatSendRequestDto dto, UUID senderId, ChatSenderRole senderRole) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ChatMessage message = ChatMessage.builder()
                .project(project)
                .sender(sender)
                .senderRole(senderRole)
                .text(dto.getText())
                .build();

        return mapToDto(chatMessageRepository.save(message));
    }

    private ChatMessageDto mapToDto(ChatMessage m) {
        return ChatMessageDto.builder()
                .id(m.getId())
                .projectId(m.getProject().getId())
                .senderId(m.getSender().getId())
                .senderName(m.getSender().getFullName())
                .senderRole(m.getSenderRole())
                .text(m.getText())
                .createdAt(m.getCreatedAt())
                .isModerated(m.getIsModerated())
                .build();
    }
}
