package com.learnsphere.backend.dto;

public record ProfileRequest(
        String branch,
        Integer semester,
        Double cgpa,
        String skills,
        String interests,
        String careerGoal,
        String targetCompany
) {}