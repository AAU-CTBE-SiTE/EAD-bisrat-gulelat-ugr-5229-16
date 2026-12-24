package com.example.lab12.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body for the AI chat endpoint.
 */
public class ChatRequest {

    @NotBlank(message = "Message must not be blank")
    private String message;

    public ChatRequest() {
    }

    public ChatRequest(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
