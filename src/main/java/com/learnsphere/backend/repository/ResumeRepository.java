package com.learnsphere.backend.repository;

import com.learnsphere.backend.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByUser_IdOrderByIdDesc(Long userId);
    Optional<Resume> findFirstByUser_IdOrderByIdDesc(Long userId);
    Optional<Resume> findByIdAndUser_Id(Long id, Long userId);
}