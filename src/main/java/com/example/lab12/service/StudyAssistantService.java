package com.example.lab12.service;

import com.example.lab12.dto.ChatRequest;
import com.example.lab12.dto.ChatResponse;
import com.example.lab12.dto.QuizRequest;
import com.example.lab12.dto.QuizResponse;
import com.example.lab12.dto.SummarizeRequest;
import com.example.lab12.dto.SummarizeResponse;
import com.example.lab12.exception.AiServiceException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import java.net.ConnectException;
import java.time.Instant;

/**
 * Service layer containing all AI Study Assistant business logic powered by Spring AI ChatClient.
 */
@Service
public class StudyAssistantService {

    private final ChatClient chatClient;

    public StudyAssistantService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public ChatResponse chat(ChatRequest request) {
        String systemPrompt = "You are a helpful university study assistant. "
                + "Answer the student's question clearly, accurately, and concisely.";
        String reply = callAiModel(systemPrompt, request.getMessage());
        return new ChatResponse(reply, Instant.now());
    }

    public SummarizeResponse summarize(SummarizeRequest request) {
        String systemPrompt = "You are a study assistant that summarizes academic text. "
                + "Provide a clear, concise summary highlighting the key points.";
        String userPrompt = "Summarize the following text:\n\n" + request.getText();
        String summary = callAiModel(systemPrompt, userPrompt);
        return new SummarizeResponse(summary, Instant.now());
    }

    public QuizResponse generateQuiz(QuizRequest request) {
        String systemPrompt = "You are a university tutor creating study quizzes. "
                + "Generate clear multiple-choice or short-answer questions and include an answer key at the end.";
        String userPrompt = String.format(
                "Create a study quiz with %d question(s) on the topic: %s. Include answers for each question.",
                request.getNumberOfQuestions(),
                request.getTopic()
        );
        String quiz = callAiModel(systemPrompt, userPrompt);
        return new QuizResponse(
                request.getTopic(),
                request.getNumberOfQuestions(),
                quiz,
                Instant.now()
        );
    }

    private String callAiModel(String systemPrompt, String userPrompt) {
        try {
            String response = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .call()
                    .content();

            if (response == null || response.isBlank()) {
                throw new AiServiceException(
                        "The AI model returned an empty response.",
                        HttpStatus.BAD_GATEWAY
                );
            }
            return response.trim();
        } catch (AiServiceException ex) {
            throw ex;
        } catch (ResourceAccessException ex) {
            throw new AiServiceException(
                    "Unable to connect to the AI model provider (Ollama). Ensure Ollama is running and the model is pulled.",
                    HttpStatus.SERVICE_UNAVAILABLE,
                    ex
            );
        } catch (RuntimeException ex) {
            if (isConnectionFailure(ex)) {
                throw new AiServiceException(
                        "Unable to connect to the AI model provider (Ollama). Ensure Ollama is running and the model is pulled.",
                        HttpStatus.SERVICE_UNAVAILABLE,
                        ex
                );
            }
            throw new AiServiceException(
                    "Unexpected error while communicating with the AI model: " + ex.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ex
            );
        }
    }

    private boolean isConnectionFailure(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof ConnectException || current instanceof ResourceAccessException) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
