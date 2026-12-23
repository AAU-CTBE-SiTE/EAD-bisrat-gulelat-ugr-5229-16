package com.example.lab12.dto;

import java.time.Instant;

/**
 * Response body returned by the quiz generation endpoint.
 */
public class QuizResponse {

    private String topic;
    private int numberOfQuestions;
    private String quiz;
    private Instant timestamp;

    public QuizResponse() {
    }

    public QuizResponse(String topic, int numberOfQuestions, String quiz, Instant timestamp) {
        this.topic = topic;
        this.numberOfQuestions = numberOfQuestions;
        this.quiz = quiz;
        this.timestamp = timestamp;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public int getNumberOfQuestions() {
        return numberOfQuestions;
    }

    public void setNumberOfQuestions(int numberOfQuestions) {
        this.numberOfQuestions = numberOfQuestions;
    }

    public String getQuiz() {
        return quiz;
    }

    public void setQuiz(String quiz) {
        this.quiz = quiz;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
