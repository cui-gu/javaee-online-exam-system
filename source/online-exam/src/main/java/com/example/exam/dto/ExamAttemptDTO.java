package com.example.exam.dto;

import com.example.exam.domain.ExamAttempt;
import com.example.exam.domain.ExamPaper;
import com.example.exam.domain.UserAccount;

import java.math.BigDecimal;
import java.util.Date;

public class ExamAttemptDTO {

    private Long id;
    private ExamPaper paper;
    private UserAccount user;
    private ExamAttempt.Status status;
    private Date startTime;
    private Date submitTime;
    private BigDecimal totalScore;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ExamPaper getPaper() {
        return paper;
    }

    public void setPaper(ExamPaper paper) {
        this.paper = paper;
    }

    public UserAccount getUser() {
        return user;
    }

    public void setUser(UserAccount user) {
        this.user = user;
    }

    public ExamAttempt.Status getStatus() {
        return status;
    }

    public void setStatus(ExamAttempt.Status status) {
        this.status = status;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(Date submitTime) {
        this.submitTime = submitTime;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }
}
