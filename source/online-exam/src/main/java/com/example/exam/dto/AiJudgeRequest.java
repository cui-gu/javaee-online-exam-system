package com.example.exam.dto;

import com.example.exam.domain.ExamAnswer;

import java.util.List;

public class AiJudgeRequest {
    private List<ExamAnswer> questions;

    public AiJudgeRequest(List<ExamAnswer> questions) {
        this.questions = questions;
    }

    public List<ExamAnswer> getQuestions() {
        return questions;
    }

    public void setQuestions(List<ExamAnswer> questions) {
        this.questions = questions;
    }
}
