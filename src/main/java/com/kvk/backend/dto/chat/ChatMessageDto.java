package com.kvk.backend.dto.chat;

import com.kvk.backend.model.chat.ChatSenderRole;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDto {
    private Long id;
    private UUID projectId;
    private UUID senderId;
    private String senderName;
    private ChatSenderRole senderRole;
    private String text;
    private LocalDateTime createdAt;
    private Boolean isModerated;
}
