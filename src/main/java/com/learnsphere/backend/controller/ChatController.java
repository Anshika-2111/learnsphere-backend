package com.learnsphere.backend.controller;

import com.learnsphere.backend.dto.ChatMessageDto;
import com.learnsphere.backend.dto.ChatRequest;
import com.learnsphere.backend.dto.ChatResponse;
import com.learnsphere.backend.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ChatResponse chat(Authentication auth, @Valid @RequestBody ChatRequest req) {
        return new ChatResponse(chatService.chat(auth.getName(), req.message()));
    }

    @GetMapping("/history")
    public List<ChatMessageDto> history(Authentication auth) {
        return chatService.history(auth.getName());
    }

    @DeleteMapping("/history")
    public ResponseEntity<Void> clear(Authentication auth) {
        chatService.clear(auth.getName());
        return ResponseEntity.noContent().build();
    }
}