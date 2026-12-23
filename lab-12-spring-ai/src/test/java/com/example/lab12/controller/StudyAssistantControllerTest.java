package com.example.lab12.controller;

import com.example.lab12.dto.ChatRequest;
import com.example.lab12.dto.ChatResponse;
import com.example.lab12.dto.QuizRequest;
import com.example.lab12.dto.QuizResponse;
import com.example.lab12.dto.SummarizeRequest;
import com.example.lab12.dto.SummarizeResponse;
import com.example.lab12.exception.AiServiceException;
import com.example.lab12.exception.GlobalExceptionHandler;
import com.example.lab12.service.StudyAssistantService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudyAssistantController.class)
@Import(GlobalExceptionHandler.class)
class StudyAssistantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudyAssistantService studyAssistantService;

    @Test
    void chat_returnsOkWhenRequestIsValid() throws Exception {
        ChatResponse mockResponse = new ChatResponse("Polymorphism allows objects to take many forms.", Instant.now());
        when(studyAssistantService.chat(any(ChatRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ChatRequest("Explain polymorphism"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("Polymorphism allows objects to take many forms."))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void chat_returnsBadRequestWhenMessageIsBlank() throws Exception {
        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ChatRequest("   "))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.message").value("Message must not be blank"));
    }

    @Test
    void summarize_returnsOkWhenRequestIsValid() throws Exception {
        SummarizeResponse mockResponse = new SummarizeResponse("Concise summary of the text.", Instant.now());
        when(studyAssistantService.summarize(any(SummarizeRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/ai/summarize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SummarizeRequest("Long academic paragraph..."))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").value("Concise summary of the text."))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void summarize_returnsBadRequestWhenTextIsMissing() throws Exception {
        mockMvc.perform(post("/api/ai/summarize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.text").value("Text to summarize must not be blank"));
    }

    @Test
    void quiz_returnsOkWhenRequestIsValid() throws Exception {
        QuizResponse mockResponse = new QuizResponse("Spring Boot", 3, "Q1... Q2... Q3...", Instant.now());
        when(studyAssistantService.generateQuiz(any(QuizRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/ai/quiz")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new QuizRequest("Spring Boot", 3))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topic").value("Spring Boot"))
                .andExpect(jsonPath("$.numberOfQuestions").value(3))
                .andExpect(jsonPath("$.quiz").value("Q1... Q2... Q3..."));
    }

    @Test
    void quiz_returnsBadRequestWhenQuestionCountIsInvalid() throws Exception {
        mockMvc.perform(post("/api/ai/quiz")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new QuizRequest("Databases", 0))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.numberOfQuestions")
                        .value("Number of questions must be at least 1"));
    }

    @Test
    void quiz_returnsBadRequestWhenQuestionCountExceedsMax() throws Exception {
        mockMvc.perform(post("/api/ai/quiz")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new QuizRequest("Databases", 25))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.numberOfQuestions")
                        .value("Number of questions must not exceed 20"));
    }

    @Test
    void chat_returnsServiceUnavailableWhenAiProviderIsDown() throws Exception {
        when(studyAssistantService.chat(any(ChatRequest.class)))
                .thenThrow(new AiServiceException("Unable to connect to Ollama", HttpStatus.SERVICE_UNAVAILABLE));

        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ChatRequest("Hello"))))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.message").value("Unable to connect to Ollama"));
    }

    @Test
    void chat_returnsBadRequestWhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
