package com.example.exam.dto;

public class CategoryErrorRateDTO {

    private String category;
    private long totalQuestions;
    private long incorrectQuestions;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(long totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public long getIncorrectQuestions() {
        return incorrectQuestions;
    }

    public void setIncorrectQuestions(long incorrectQuestions) {
        this.incorrectQuestions = incorrectQuestions;
    }
}