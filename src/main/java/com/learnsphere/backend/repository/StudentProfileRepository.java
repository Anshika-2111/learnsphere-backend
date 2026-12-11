package com.learnsphere.backend.repository;

import com.learnsphere.backend.entity.StudentProfile;
import com.learnsphere.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    Optional<StudentProfile> findByUser(User user);
}