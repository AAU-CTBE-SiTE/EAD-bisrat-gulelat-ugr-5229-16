package com.example.lab12.service;

import com.example.lab12.dto.ChatRequest;
import com.example.lab12.dto.ChatResponse;
import com.example.lab12.dto.QuizRequest;
import com.example.lab12.dto.QuizResponse;
import com.example.lab12.dto.SummarizeRequest;
import com.example.lab12.dto.SummarizeResponse;
import com.example.lab12.exception.AiServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.ResourceAccessException;

import java.net.ConnectException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudyAssistantServiceTest {

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    private StudyAssistantService studyAssistantService;

    @BeforeEach
    void setUp() {
        studyAssistantService = new StudyAssistantService(chatClient);
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);
    }

    @Test
    void chat_returnsReplyFromChatClient() {
        when(callResponseSpec.content()).thenReturn("Dependency Injection is a design pattern where dependencies are provided externally.");

        ChatResponse response = studyAssistantService.chat(new ChatRequest("What is Dependency Injection?"));

        assertNotNull(response);
        assertEquals("Dependency Injection is a design pattern where dependencies are provided externally.", response.getReply());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void summarize_returnsSummaryFromChatClient() {
        when(callResponseSpec.content()).thenReturn("Spring Boot simplifies Java web application setup.");

        SummarizeResponse response = studyAssistantService.summarize(
                new SummarizeRequest("Spring Boot makes it easy to create stand-alone, production-grade Spring applications.")
        );

        assertNotNull(response);
        assertEquals("Spring Boot simplifies Java web application setup.", response.getSummary());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void generateQuiz_returnsQuizFromChatClient() {
        when(callResponseSpec.content()).thenReturn("Q1: What is JVM?\nAnswer: Java Virtual Machine.");

        QuizResponse response = studyAssistantService.generateQuiz(new QuizRequest("Java Basics", 1));

        assertNotNull(response);
        assertEquals("Java Basics", response.getTopic());
        assertEquals(1, response.getNumberOfQuestions());
        assertTrue(response.getQuiz().contains("Q1:"));
        assertNotNull(response.getTimestamp());
    }

    @Test
    void chat_throwsServiceUnavailableWhenOllamaConnectionFails() {
        ResourceAccessException connectionError = new ResourceAccessException(
                "I/O error on POST request",
                new ConnectException("Connection refused")
        );
        when(requestSpec.call()).thenThrow(connectionError);

        AiServiceException exception = assertThrows(
                AiServiceException.class,
                () -> studyAssistantService.chat(new ChatRequest("Hello"))
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatus());
        assertTrue(exception.getMessage().contains("Ollama"));
    }

    @Test
    void chat_throwsInternalServerErrorOnUnexpectedRuntimeException() {
        when(requestSpec.call()).thenThrow(new IllegalStateException("Unexpected model error"));

        AiServiceException exception = assertThrows(
                AiServiceException.class,
                () -> studyAssistantService.chat(new ChatRequest("Hello"))
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatus());
    }

    @Test
    void chat_throwsBadGatewayWhenAiReturnsBlankResponse() {
        when(callResponseSpec.content()).thenReturn("   ");

        AiServiceException exception = assertThrows(
                AiServiceException.class,
                () -> studyAssistantService.chat(new ChatRequest("Hello"))
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
    }
}
