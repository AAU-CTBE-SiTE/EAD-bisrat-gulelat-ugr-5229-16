package com.example.lab12.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body for the text summarization endpoint.
 */
public class SummarizeRequest {

    @NotBlank(message = "Text to summarize must not be blank")
    private String text;

    public SummarizeRequest() {
    }

    public SummarizeRequest(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
