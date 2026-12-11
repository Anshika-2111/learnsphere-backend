package com.learnsphere.backend.dto;

import java.util.List;
import java.util.Map;

public record MlAnalysisResult(
        String role,
        double atsScore,
        double sectionScore, int sectionMax,
        double keywordScore, int keywordMax,
        double formattingScore, int formattingMax,
        List<String> sectionsFound, List<String> sectionsMissing,
        List<String> matchedKeywords, List<String> missingKeywords,
        Map<String, Boolean> formattingChecks,
        List<Map<String, Object>> similarResumes) {}