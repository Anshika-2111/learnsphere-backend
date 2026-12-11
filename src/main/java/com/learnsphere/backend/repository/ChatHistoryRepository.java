package com.learnsphere.backend.repository;

import com.learnsphere.backend.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {
    List<ChatHistory> findTop6ByUser_IdOrderByIdDesc(Long userId);
    List<ChatHistory> findTop50ByUser_IdOrderByIdDesc(Long userId);
    void deleteByUser_Id(Long userId);
}