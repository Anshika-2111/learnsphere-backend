package com.learnsphere.backend.service;

import com.learnsphere.backend.dto.ProfileRequest;
import com.learnsphere.backend.dto.ProfileResponse;
import com.learnsphere.backend.entity.StudentProfile;
import com.learnsphere.backend.entity.User;
import com.learnsphere.backend.exception.ResourceNotFoundException;
import com.learnsphere.backend.repository.StudentProfileRepository;
import com.learnsphere.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final StudentProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ProfileResponse getProfile() {
        StudentProfile profile = profileFor(currentUser());
        return toResponse(profile);
    }

    @Transactional
    public ProfileResponse updateProfile(ProfileRequest request) {
        StudentProfile profile = profileFor(currentUser());

        profile.setBranch(request.branch());
        profile.setSemester(request.semester());
        profile.setCgpa(request.cgpa());
        profile.setSkills(request.skills());
        profile.setInterests(request.interests());
        profile.setCareerGoal(request.careerGoal());
        profile.setTargetCompany(request.targetCompany());
        profile.setUpdatedAt(Instant.now());

        return toResponse(profileRepository.save(profile));
    }

    private User currentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private StudentProfile profileFor(User user) {
        return profileRepository.findByUser(user)
                .orElseGet(() -> profileRepository.save(StudentProfile.builder().user(user).build()));
    }

    private ProfileResponse toResponse(StudentProfile profile) {
        return new ProfileResponse(
                profile.getId(),
                profile.getBranch(),
                profile.getSemester(),
                profile.getCgpa(),
                profile.getSkills(),
                profile.getInterests(),
                profile.getCareerGoal(),
                profile.getTargetCompany()
        );
    }
}