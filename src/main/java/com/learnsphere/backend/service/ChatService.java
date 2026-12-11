package com.learnsphere.backend.service;

import com.learnsphere.backend.dto.ChatMessageDto;
import com.learnsphere.backend.entity.ChatHistory;
import com.learnsphere.backend.entity.User;
import com.learnsphere.backend.llm.GroqChatClient;
import com.learnsphere.backend.repository.ChatHistoryRepository;
import com.learnsphere.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChatService {

    private static final String SYSTEM = """
            You are LearnSphere AI, a friendly career and academic mentor for Indian engineering students.
            Personalise every answer using the student profile below. Be practical, specific and concise.
            Use markdown. If the question is unrelated to studies/career/tech, gently steer back.
            LANGUAGE: Always reply in clear, simple English, even if the student writes in Hindi or Hinglish.
            Never reply in Devanagari or Hinglish.

            STUDENT PROFILE:
            %s
            """;

    private final UserRepository userRepository;
    private final ChatHistoryRepository chatRepo;
    private final GroqChatClient groq;
    private final ProfileContextBuilder profileContext;

    public String chat(String email, String message) {
        User user = loadUser(email);

        List<ChatHistory> recent = new ArrayList<>(chatRepo.findTop6ByUser_IdOrderByIdDesc(user.getId()));
        Collections.reverse(recent);

        List<Map<String, String>> msgs = new ArrayList<>();
        msgs.add(Map.of("role", "system", "content", SYSTEM.formatted(profileContext.build(user.getId()))));
        recent.forEach(h -> msgs.add(Map.of("role", h.getRole(), "content", h.getContent())));
        msgs.add(Map.of("role", "user", "content", message));

        String reply = groq.chat(msgs);

        chatRepo.save(ChatHistory.builder().user(user).role("user").content(message).build());
        chatRepo.save(ChatHistory.builder().user(user).role("assistant").content(reply).build());
        return reply;
    }

    public List<ChatMessageDto> history(String email) {
        User user = loadUser(email);
        List<ChatHistory> list = new ArrayList<>(chatRepo.findTop50ByUser_IdOrderByIdDesc(user.getId()));
        Collections.reverse(list);
        return list.stream()
                .map(h -> new ChatMessageDto(h.getRole(), h.getContent(), h.getCreatedAt()))
                .toList();
    }

    @Transactional
    public void clear(String email) {
        chatRepo.deleteByUser_Id(loadUser(email).getId());
    }

    private User loadUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}