package com.learnsphere.backend.dto;

import com.learnsphere.backend.entity.Resume;
import java.time.LocalDateTime;

public record ResumeResponse(Long id, String fileName, String targetRole, int pageCount,
                             int charCount, LocalDateTime uploadedAt, String extractedText) {

    public static ResumeResponse of(Resume r, boolean withText) {
        return new ResumeResponse(r.getId(), r.getFileName(), r.getTargetRole(), r.getPageCount(),
                r.getExtractedText().length(), r.getUploadedAt(), withText ? r.getExtractedText() : null);
    }
}