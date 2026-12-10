package com.example.ai.controller;

import com.example.ai.service.AiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/ask")
    public AiService.Answer ask(@RequestParam String question) {
        return aiService.ask(question);
    }

    @PostMapping("/ask")
    public AiService.Answer ask(@RequestBody Question body) {
        return aiService.ask(body.question());
    }

    public record Question(String question) {
    }
}
