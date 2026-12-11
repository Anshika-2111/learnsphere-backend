package com.learnsphere.backend.dto;

public record ResumeAnalysisResponse(MlAnalysisResult scores, String explanation) {}