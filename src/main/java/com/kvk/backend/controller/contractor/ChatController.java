package com.kvk.backend.controller.contractor;

import com.kvk.backend.service.chat.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("contractorChatController")
@RequestMapping("/api/contractor/projects/{projectId}/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/messages")
    public ResponseEntity<String> getMessages() {
        return ResponseEntity.ok("Messages");
    }

    @PostMapping("/messages")
    public ResponseEntity<String> sendMessage() {
        return ResponseEntity.ok("Message Sent");
    }
}
