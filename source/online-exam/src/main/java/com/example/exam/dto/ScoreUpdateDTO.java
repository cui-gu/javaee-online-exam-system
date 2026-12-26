package com.example.exam.dto;

import java.math.BigDecimal;

public class ScoreUpdateDTO {
    private Long answerId;
    private BigDecimal score;

    public Long getAnswerId() {
        return answerId;
    }

    public void setAnswerId(Long answerId) {
        this.answerId = answerId;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }
}
