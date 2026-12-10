package com.example.ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AiService {

    private static final String INSTRUCTIONS = """
            You answer questions about customer orders using only the facts given.
            Every fact is relevant: if several customers match, name all of them.
            A customer with 0 orders has ordered nothing, so answer 0.
            Do not invent anything. Always reply in full sentences,
            for example: "Customer 102 has ordered Samsung 29."
            When asked how many, reply like: "Customer 105 has 7 orders."
            """;

    private final FactBuilder factBuilder;
    private final ChatClient chatClient;

    public AiService(FactBuilder factBuilder, ChatClient.Builder builder) {
        this.factBuilder = factBuilder;
        this.chatClient = builder.defaultSystem(INSTRUCTIONS).build();
    }

    public Answer ask(String question) {
        if (question == null || question.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "question is required");
        }
        List<String> facts = factBuilder.factsFor(question);
        if (facts.isEmpty()) {
            return new Answer(question, "I found no matching data in the database.", facts);
        }
        try {
            String answer = chatClient.prompt()
                    .user("Facts:\n" + String.join("\n", facts) + "\n\nQuestion: " + question)
                    .call()
                    .content();
            return new Answer(question, answer, facts);
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Ollama is unavailable: " + ex.getMessage());
        }
    }

    public record Answer(String question, String answer, List<String> facts) {
    }
}
