package com.graspify.controller;

import com.graspify.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class AiController {

    private final AiService aiService;

    @PostMapping("/ask")
    public ResponseEntity<?> ask(@RequestBody Map<String, Object> body) {
        try {
            String question = body.get("question") != null ? body.get("question").toString() : "";
            String context = body.getOrDefault("context", "").toString();
            Map<String, String> userProfile = (Map<String, String>) body.get("userProfile");

            if (question == null || question.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Question is required"));
            }

            String userName = userProfile != null ? userProfile.getOrDefault("name", "") : "";
            String userEducation = userProfile != null ? userProfile.getOrDefault("education", "") : "";
            String userBirthDate = userProfile != null ? userProfile.getOrDefault("birthDate", "") : "";

            String personalizedContext = context;
            if (!userName.isEmpty()) {
                personalizedContext += " The user's name is " + userName + ". ";
            }
            if (!userEducation.isEmpty()) {
                personalizedContext += " The user is studying " + userEducation + ". ";
            }
            if (!userBirthDate.isEmpty()) {
                personalizedContext += " The user's birth date is " + userBirthDate + ". ";
            }

            String answer = aiService.askGroq(question, personalizedContext);
            return ResponseEntity.ok(Map.of("answer", answer));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
