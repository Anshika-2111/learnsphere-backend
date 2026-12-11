package com.learnsphere.backend.llm;

import com.learnsphere.backend.entity.StudentProfile;
import com.learnsphere.backend.entity.User;
import com.learnsphere.backend.repository.StudentProfileRepository;
import com.learnsphere.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiService {

    private final GroqService groqService;
    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;

    private static final Map<String, String> TASK_INSTRUCTIONS = Map.of(
            "roadmap", "Generate a personalized, month-wise learning roadmap for the student's goal. Use tables and phases.",
            "skill_gap", "Analyze the gap between the student's current skills and what's needed for their target role/company. List missing skills, prioritized by importance.",
            "projects", "Recommend 3-5 specific project ideas that would strengthen the student's profile for their career goal. Include tech stack suggestions for each.",
            "placement_plan", "Create a structured placement preparation plan (DSA, system design, resume, mock interviews) tailored to the student's target company and timeline."
    );

    public String generate(String taskType, String userInput) {
        StudentProfile profile = currentProfile();
        String instruction = TASK_INSTRUCTIONS.getOrDefault(taskType,
                "Help the student with their request based on their profile.");

        String systemPrompt = buildSystemPrompt(instruction, profile);
        return groqService.generateResponse(systemPrompt, userInput);
    }

    private String buildSystemPrompt(String taskInstruction, StudentProfile profile) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an academic and career guidance assistant for engineering students in India. ");
        sb.append(taskInstruction).append(" ");
        sb.append("Give specific, practical, actionable advice. Use bullet points or tables where helpful.\n\n");
        sb.append("Student profile (use this to personalize your response):\n");

        sb.append("- Branch: ").append(valueOrUnknown(profile.getBranch())).append("\n");
        sb.append("- Semester: ").append(profile.getSemester() != null ? profile.getSemester() : "unknown").append("\n");
        sb.append("- CGPA: ").append(profile.getCgpa() != null ? profile.getCgpa() : "unknown").append("\n");
        sb.append("- Current skills: ").append(valueOrUnknown(profile.getSkills())).append("\n");
        sb.append("- Interests: ").append(valueOrUnknown(profile.getInterests())).append("\n");
        sb.append("- Career goal: ").append(valueOrUnknown(profile.getCareerGoal())).append("\n");
        sb.append("- Target company: ").append(valueOrUnknown(profile.getTargetCompany())).append("\n");

        return sb.toString();
    }

    private String valueOrUnknown(String value) {
        return (value == null || value.isBlank()) ? "not specified" : value;
    }

    private StudentProfile currentProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return profileRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
    }
}