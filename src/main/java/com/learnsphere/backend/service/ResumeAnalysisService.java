package com.learnsphere.backend.service;

import com.learnsphere.backend.dto.MlAnalysisResult;
import com.learnsphere.backend.dto.ResumeAnalysisResponse;
import com.learnsphere.backend.entity.Resume;
import com.learnsphere.backend.entity.User;
import com.learnsphere.backend.llm.GroqChatClient;
import com.learnsphere.backend.repository.ResumeRepository;
import com.learnsphere.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResumeAnalysisService {

    private static final String SYSTEM = """
            You are LearnSphere AI's resume reviewer for Indian engineering students.
            A scoring engine has ALREADY computed the numbers you receive. Rules:
            1. Quote the ATS score and the three sub-scores EXACTLY as given. Never compute, estimate,
               adjust, or mention any other score, rating or overall-quality percentage.
            2. Explain WHY the score is what it is, using only the computed results and the resume text.
            3. Never invent employers, tools, or metrics that are not in the resume. Where a number is
               needed in a rewrite, use a placeholder like [X%] for the student to fill in.
            4. Reply in clear English, markdown, under 600 words, with exactly these sections:
               ## Verdict
               ## Section breakdown
               ## Keyword gaps (top 5 missing keywords and where they could honestly fit)
               ## Formatting
               ## Rewrite these bullets (3 weakest bullets: Before / After, with named stack, scale, outcome)
               ## Next steps (3-5 actions)
            """;

    private static final Pattern FRACTION =
            Pattern.compile("(\\d{1,3}(?:\\.\\d+)?)\\s*(?:/\\s*|\\s+out of\\s+)(100|45|35|20)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern LABELLED =
            Pattern.compile("(?i)\\b((?:ats|overall|total|final)\\s+score(?:\\s+(?:is|of|=|:))?\\s*\\**)\\s*(\\d{1,3}(?:\\.\\d+)?)(?!\\s*(?:/|out of|\\.\\d))");

    private final ResumeRepository resumeRepo;
    private final UserRepository userRepository;
    private final ResumeMlClient ml;
    private final GroqChatClient groq;

    public ResumeAnalysisResponse analyze(String email, Long resumeId, String targetRole) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        Resume resume = (resumeId == null
                ? resumeRepo.findFirstByUser_IdOrderByIdDesc(user.getId())
                : resumeRepo.findByIdAndUser_Id(resumeId, user.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));

        String role = (targetRole != null && !targetRole.isBlank()) ? targetRole.trim() : resume.getTargetRole();
        MlAnalysisResult r = ml.analyze(resume.getExtractedText(), role, resume.getPageCount());

        String reply = groq.chat(List.of(
                Map.of("role", "system", "content", SYSTEM),
                Map.of("role", "user", "content", buildPrompt(r, resume.getExtractedText()))));
        return new ResumeAnalysisResponse(r, normalizeScores(reply, r));
    }

    private String buildPrompt(MlAnalysisResult r, String text) {
        String failed = r.formattingChecks().entrySet().stream()
                .filter(e -> !e.getValue()).map(Map.Entry::getKey).collect(Collectors.joining(", "));
        String similar = r.similarResumes() == null ? "" : r.similarResumes().stream()
                .map(m -> m.get("category") + " (similarity " + m.get("similarity") + ")")
                .collect(Collectors.joining(", "));
        return """
                COMPUTED RESULTS (fixed):
                Target role: %s
                ATS score: %s/100 (sections %s/35, keywords %s/45, formatting %s/20)
                Sections found: %s
                Sections missing: %s
                Keywords matched: %s
                Keywords missing: %s
                Formatting checks failed: %s
                Most similar resumes in corpus: %s

                RESUME TEXT:
                %s
                """.formatted(r.role(), fmt(r.atsScore()), fmt(r.sectionScore()), fmt(r.keywordScore()),
                fmt(r.formattingScore()), r.sectionsFound(), r.sectionsMissing(), r.matchedKeywords(),
                r.missingKeywords(), failed.isEmpty() ? "none" : failed, similar.isEmpty() ? "n/a" : similar,
                text.length() > 6000 ? text.substring(0, 6000) : text);
    }

    /** LLM ne agar koi alag score likha ho to usse engine ke score se replace kar deta hai. */
    static String normalizeScores(String text, MlAnalysisResult r) {
        Matcher m = FRACTION.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String den = m.group(2);
            if (m.group().toLowerCase().contains("out of") && !den.equals("100")) {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group()));
                continue;
            }
            double v = switch (den) {
                case "100" -> r.atsScore();
                case "35" -> r.sectionScore();
                case "45" -> r.keywordScore();
                default -> r.formattingScore();
            };
            m.appendReplacement(sb, Matcher.quoteReplacement(fmt(v) + "/" + den));
        }
        m.appendTail(sb);

        Matcher l = LABELLED.matcher(sb.toString());
        StringBuilder out = new StringBuilder();
        while (l.find()) {
            l.appendReplacement(out, Matcher.quoteReplacement(l.group(1) + " " + fmt(r.atsScore())));
        }
        l.appendTail(out);
        return out.toString();
    }

    private static String fmt(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }
}