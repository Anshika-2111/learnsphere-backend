package com.learnsphere.backend.dto;

public record ProfileResponse(
        Long id,
        String branch,
        Integer semester,
        Double cgpa,
        String skills,
        String interests,
        String careerGoal,
        String targetCompany
) {}