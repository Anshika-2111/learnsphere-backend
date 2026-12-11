package com.learnsphere.backend.controller;

import com.learnsphere.backend.dto.ResumeAnalysisResponse;
import com.learnsphere.backend.dto.ResumeAnalyzeRequest;
import com.learnsphere.backend.dto.ResumeResponse;
import com.learnsphere.backend.service.ResumeAnalysisService;
import com.learnsphere.backend.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;
    private final ResumeAnalysisService analysisService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResumeResponse upload(Authentication auth,
                                 @RequestParam("file") MultipartFile file,
                                 @RequestParam(value = "targetRole", required = false) String targetRole) {
        return resumeService.upload(auth.getName(), file, targetRole);
    }

    @PostMapping("/analyze")
    public ResumeAnalysisResponse analyze(Authentication auth,
                                          @RequestBody(required = false) ResumeAnalyzeRequest req) {
        return analysisService.analyze(auth.getName(),
                req == null ? null : req.resumeId(), req == null ? null : req.targetRole());
    }

    @GetMapping
    public List<ResumeResponse> list(Authentication auth) {
        return resumeService.list(auth.getName());
    }

    @GetMapping("/latest")
    public ResumeResponse latest(Authentication auth) {
        return resumeService.latest(auth.getName());
    }

    @GetMapping("/{id}")
    public ResumeResponse get(Authentication auth, @PathVariable Long id) {
        return resumeService.get(auth.getName(), id);
    }
}