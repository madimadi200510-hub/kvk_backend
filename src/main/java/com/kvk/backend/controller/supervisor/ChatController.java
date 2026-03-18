package com.kvk.backend.controller.supervisor;

import com.kvk.backend.dto.chat.ChatMessageDto;
import com.kvk.backend.dto.chat.ChatSendRequestDto;
import com.kvk.backend.model.chat.ChatSenderRole;
import com.kvk.backend.service.chat.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("supervisorChatController")
@RequestMapping("/api/supervisor/projects/{projectId}/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/messages")
    public ResponseEntity<List<ChatMessageDto>> getMessages(@PathVariable UUID projectId) {
        return ResponseEntity.ok(chatService.getMessagesForProject(projectId));
    }

    @PostMapping("/messages")
    public ResponseEntity<ChatMessageDto> sendMessage(
            @PathVariable UUID projectId,
            @RequestBody ChatSendRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID senderId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(chatService.sendMessage(projectId, dto, senderId, ChatSenderRole.SUPERVISOR));
    }
}
