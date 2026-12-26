package com.example.exam.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class AiGradingRequest {

    private List<AiGradingQuestion> questions;

    public AiGradingRequest() {
    }

    public AiGradingRequest(List<AiGradingQuestion> questions) {
        this.questions = questions;
    }

    public List<AiGradingQuestion> getQuestions() {
        return questions;
    }

    public void setQuestions(List<AiGradingQuestion> questions) {
        this.questions = questions;
    }

    public static class AiGradingQuestion {
        private Long id;
        private String type;
        private String question;
        private Object score;

        @JsonProperty("correct_answer")
        private Object correctAnswer;

        @JsonProperty("user_answer")
        private Object userAnswer;

        public AiGradingQuestion() {
        }

        public AiGradingQuestion(Long id, String type, String question, Object score, Object correctAnswer, Object userAnswer) {
            this.id = id;
            this.type = type;
            this.question = question;
            this.score = score;
            this.correctAnswer = correctAnswer;
            this.userAnswer = userAnswer;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getQuestion() {
            return question;
        }

        public void setQuestion(String question) {
            this.question = question;
        }

        public Object getScore() {
            return score;
        }

        public void setScore(Object score) {
            this.score = score;
        }

        public Object getCorrectAnswer() {
            return correctAnswer;
        }

        public void setCorrectAnswer(Object correctAnswer) {
            this.correctAnswer = correctAnswer;
        }

        public Object getUserAnswer() {
            return userAnswer;
        }

        public void setUserAnswer(Object userAnswer) {
            this.userAnswer = userAnswer;
        }
    }
}
