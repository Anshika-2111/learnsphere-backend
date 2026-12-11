package com.learnsphere.backend.service;

import com.learnsphere.backend.dto.ResumeResponse;
import com.learnsphere.backend.entity.Resume;
import com.learnsphere.backend.entity.User;
import com.learnsphere.backend.repository.ResumeRepository;
import com.learnsphere.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final int MIN_CHARS = 100;

    private final ResumeRepository resumeRepo;
    private final UserRepository userRepository;

    public ResumeResponse upload(String email, MultipartFile file, String targetRole) {
        User user = loadUser(email);

        if (file == null || file.isEmpty()) throw err(HttpStatus.BAD_REQUEST, "File is empty");
        if (file.getSize() > MAX_BYTES) throw err(HttpStatus.PAYLOAD_TOO_LARGE, "File must be under 5MB");

        byte[] bytes;
        try { bytes = file.getBytes(); }
        catch (IOException e) { throw err(HttpStatus.BAD_REQUEST, "Could not read file"); }

        boolean isPdf = bytes.length > 4 && bytes[0] == '%' && bytes[1] == 'P' && bytes[2] == 'D' && bytes[3] == 'F';
        if (!isPdf) throw err(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only PDF files are allowed");

        String text;
        int pages;
        try (PDDocument doc = Loader.loadPDF(bytes)) {
            pages = doc.getNumberOfPages();
            text = new PDFTextStripper().getText(doc);
        } catch (IOException e) {
            throw err(HttpStatus.UNPROCESSABLE_ENTITY, "Could not parse PDF (corrupt or password-protected)");
        }

        text = text.replace("\u0000", "").replace("\r", "").replaceAll("[ \\t]+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n").trim();
        if (text.length() < MIN_CHARS)
            throw err(HttpStatus.UNPROCESSABLE_ENTITY, "No text found - looks like a scanned/image PDF");

        String name = file.getOriginalFilename() == null ? "resume.pdf" : file.getOriginalFilename();
        Resume saved = resumeRepo.save(Resume.builder()
                .user(user).fileName(name)
                .targetRole(targetRole == null || targetRole.isBlank() ? null : targetRole.trim())
                .pageCount(pages).extractedText(text).build());
        return ResumeResponse.of(saved, true);
    }

    public List<ResumeResponse> list(String email) {
        return resumeRepo.findByUser_IdOrderByIdDesc(loadUser(email).getId())
                .stream().map(r -> ResumeResponse.of(r, false)).toList();
    }

    public ResumeResponse latest(String email) {
        return resumeRepo.findFirstByUser_IdOrderByIdDesc(loadUser(email).getId())
                .map(r -> ResumeResponse.of(r, true))
                .orElseThrow(() -> err(HttpStatus.NOT_FOUND, "No resume uploaded yet"));
    }

    public ResumeResponse get(String email, Long id) {
        return resumeRepo.findByIdAndUser_Id(id, loadUser(email).getId())
                .map(r -> ResumeResponse.of(r, true))
                .orElseThrow(() -> err(HttpStatus.NOT_FOUND, "Resume not found"));
    }

    private User loadUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> err(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private ResponseStatusException err(HttpStatus s, String msg) {
        return new ResponseStatusException(s, msg);
    }
}