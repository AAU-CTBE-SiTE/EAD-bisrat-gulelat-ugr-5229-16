package com.example.lab12.dto;

import java.time.Instant;

/**
 * Response body returned by the text summarization endpoint.
 */
public class SummarizeResponse {

    private String summary;
    private Instant timestamp;

    public SummarizeResponse() {
    }

    public SummarizeResponse(String summary, Instant timestamp) {
        this.summary = summary;
        this.timestamp = timestamp;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
