package com.example.exam.dto;

import com.example.exam.domain.ExamAttempt;
import com.example.exam.domain.ExamPaper;
public class ExamPageDTO {
    private ExamAttempt attempt;
    private ExamPaper paper;
    private java.util.Date deadline;

    public ExamPageDTO() {
    }

    public ExamPageDTO(ExamAttempt attempt, ExamPaper paper, java.util.Date deadline) {
        this.attempt = attempt;
        this.paper = paper;
        this.deadline = deadline;
    }

    public ExamAttempt getAttempt() {
        return attempt;
    }

    public void setAttempt(ExamAttempt attempt) {
        this.attempt = attempt;
    }

    public ExamPaper getPaper() {
        return paper;
    }

    public void setPaper(ExamPaper paper) {
        this.paper = paper;
    }

    public java.util.Date getDeadline() {
        return deadline;
    }

    public void setDeadline(java.util.Date deadline) {
        this.deadline = deadline;
    }
}
