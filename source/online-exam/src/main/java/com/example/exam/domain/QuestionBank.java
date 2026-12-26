package com.example.exam.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 题库实体类，对应 question_bank 表。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuestionBank {

    /**
     * 题目类型枚举
     */
    public enum QuestionType {
        SINGLE, MULTI, FILL, SHORT, DRAWING
    }

    /**
     * 题目ID
     */
    private Long id;
    /**
     * 题目分类
     */
    private String category;
    /**
     * 题目难度
     */
    private String difficulty;
    /**
     * 题目类型
     */
    private QuestionType questionType;
    /**
     * 题干内容
     */
    private String stem;
    /**
     * 选项，以JSON格式存储
     */
    private String optionsJson;
    /**
     * 标准答案，以JSON格式存储
     */
    private String answerJson;
    /**
     * 题目解析
     */
    private String analysis;
    /**
     * 创建者ID
     */
    private Long creatorId;
    /**
     * 题目状态 (e.g., 0: Inactive, 1: Active)
     */
    private Integer status;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 最后更新时间
     */
    private LocalDateTime updatedAt;
    /**
     * 瞬态字段，用于标记在组卷时是否被选中
     */
    private transient Boolean selected;
    /**
     * 瞬态字段，用于在组卷时存储题目的分数
     */
    private transient BigDecimal score;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public void setQuestionType(QuestionType questionType) {
        this.questionType = questionType;
    }

    public String getStem() {
        return stem;
    }

    public void setStem(String stem) {
        this.stem = stem;
    }

    public String getOptionsJson() {
        return optionsJson;
    }

    public void setOptionsJson(String optionsJson) {
        this.optionsJson = optionsJson;
    }

    public String getAnswerJson() {
        return answerJson;
    }

    public void setAnswerJson(String answerJson) {
        this.answerJson = answerJson;
    }

    public String getAnalysis() {
        return analysis;
    }

    public void setAnalysis(String analysis) {
        this.analysis = analysis;
    }

    public Long getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Long creatorId) {
        this.creatorId = creatorId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Map<String, String> getOptions() {
        if (this.optionsJson == null || this.optionsJson.isEmpty()) {
            return Collections.emptyMap();
        }
        return new Gson().fromJson(this.optionsJson, new TypeToken<Map<String, String>>() {}.getType());
    }

    public void setOptions(Map<String, String> options) {
        if (options == null || options.isEmpty()) {
            this.optionsJson = null;
        } else {
            this.optionsJson = new Gson().toJson(options);
        }
    }

    public Boolean getSelected() {
        return selected;
    }

    public void setSelected(Boolean selected) {
        this.selected = selected;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }


    public String getFormattedCorrectAnswer() {
        if (this.answerJson == null || this.answerJson.trim().isEmpty()) {
            return "未提供";
        }
        try {
            Gson gson = new Gson();
            Map<String, Object> answerMap = gson.fromJson(this.answerJson, new TypeToken<Map<String, Object>>() {}.getType());

            if (answerMap == null) return this.answerJson;

            // For FILL or SHORT, first try 'key_points', then fall back to 'correct_answer'
            if (this.questionType == QuestionType.FILL || this.questionType == QuestionType.SHORT) {
                if (answerMap.containsKey("key_points")) {
                    return formatAnswerData(answerMap.get("key_points"));
                }
            }

            // Default for all types, and fallback for FILL/SHORT
            if (answerMap.containsKey("correct_answer")) {
                return formatAnswerData(answerMap.get("correct_answer"));
            }

            return this.answerJson;
        } catch (Exception e) {
            return this.answerJson;
        }
    }

    private String formatAnswerData(Object answerData) {
        if (answerData instanceof List) {
            return ((List<?>) answerData).stream()
                                         .map(Object::toString)
                                         .collect(java.util.stream.Collectors.joining("; "));
        }
        return answerData.toString();
    }
}
