package com.example.exam.dto;

import com.example.exam.domain.ExamPaper;
import com.example.exam.domain.ExamPaperQuestion;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class ExamPaperDTO {

    private Long id;
    private String title;
    private String description;
    private BigDecimal totalScore;
    private Integer durationMinutes;
    private Date startTime;
    private Date endTime;
    private ExamPaper.PublishStatus publishStatus;
    private Long creatorId;
    private List<ExamPaperQuestion> questions;
    private boolean hasTaken;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public ExamPaper.PublishStatus getPublishStatus() {
        return publishStatus;
    }

    public void setPublishStatus(ExamPaper.PublishStatus publishStatus) {
        this.publishStatus = publishStatus;
    }

    public Long getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Long creatorId) {
        this.creatorId = creatorId;
    }

    public List<ExamPaperQuestion> getQuestions() {
        return questions;
    }

    public void setQuestions(List<ExamPaperQuestion> questions) {
        this.questions = questions;
    }

    public boolean isHasTaken() {
        return hasTaken;
    }

    public void setHasTaken(boolean hasTaken) {
        this.hasTaken = hasTaken;
    }
}
