package com.example.lab12.controller;

import com.example.lab12.dto.ChatRequest;
import com.example.lab12.dto.ChatResponse;
import com.example.lab12.dto.QuizRequest;
import com.example.lab12.dto.QuizResponse;
import com.example.lab12.dto.SummarizeRequest;
import com.example.lab12.dto.SummarizeResponse;
import com.example.lab12.service.StudyAssistantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing AI Study Assistant endpoints.
 */
@RestController
@RequestMapping("/api/ai")
public class StudyAssistantController {

    private final StudyAssistantService studyAssistantService;

    public StudyAssistantController(StudyAssistantService studyAssistantService) {
        this.studyAssistantService = studyAssistantService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(studyAssistantService.chat(request));
    }

    @PostMapping("/summarize")
    public ResponseEntity<SummarizeResponse> summarize(@Valid @RequestBody SummarizeRequest request) {
        return ResponseEntity.ok(studyAssistantService.summarize(request));
    }

    @PostMapping("/quiz")
    public ResponseEntity<QuizResponse> generateQuiz(@Valid @RequestBody QuizRequest request) {
        return ResponseEntity.ok(studyAssistantService.generateQuiz(request));
    }
}
