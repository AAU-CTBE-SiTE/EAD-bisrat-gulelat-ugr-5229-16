package com.example.lab12.dto;

import java.time.Instant;

/**
 * Response body returned by the AI chat endpoint.
 */
public class ChatResponse {

    private String reply;
    private Instant timestamp;

    public ChatResponse() {
    }

    public ChatResponse(String reply, Instant timestamp) {
        this.reply = reply;
        this.timestamp = timestamp;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
