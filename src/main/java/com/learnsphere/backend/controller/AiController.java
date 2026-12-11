package com.learnsphere.backend.controller;

import com.learnsphere.backend.llm.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/roadmap")
    public Map<String, String> generateRoadmap(@RequestBody Map<String, String> request) {
        String result = aiService.generate("roadmap", "Generate a learning roadmap for this goal: " + request.get("goal"));
        return Map.of("result", result);
    }

    @PostMapping("/skill-gap")
    public Map<String, String> generateSkillGap(@RequestBody Map<String, String> request) {
        String result = aiService.generate("skill_gap", "Analyze skill gap for this target role: " + request.get("targetRole"));
        return Map.of("result", result);
    }

    @PostMapping("/projects")
    public Map<String, String> generateProjects(@RequestBody Map<String, String> request) {
        String result = aiService.generate("projects", "Suggest projects for this focus area: " + request.get("focusArea"));
        return Map.of("result", result);
    }

    @PostMapping("/placement-plan")
    public Map<String, String> generatePlacementPlan(@RequestBody Map<String, String> request) {
        String result = aiService.generate("placement_plan", "Create a placement plan for this target company: " + request.get("targetCompany"));
        return Map.of("result", result);
    }
}