package com.example.exam.domain;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import java.util.List;
import java.util.stream.Collectors;

import java.math.BigDecimal;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 与 exam_answer 表对应的实体，涵盖 AI 判题所需字段。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExamAnswer {

    private Long id;
    private Long attemptId;
    private Long questionId;
    private QuestionType questionType;
    private String userAnswerJson;
    private String aiResultJson;
    private BigDecimal aiScore;
    private Boolean isCorrect;
    private BigDecimal finalScore;
    private JudgeSource judgeSource;
    private String judgeReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private transient QuestionBank question;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public void setQuestionType(QuestionType questionType) {
        this.questionType = questionType;
    }

    public String getUserAnswerJson() {
        return userAnswerJson;
    }

    public void setUserAnswerJson(String userAnswerJson) {
        this.userAnswerJson = userAnswerJson;
    }

    public String getAiResultJson() {
        return aiResultJson;
    }

    public void setAiResultJson(String aiResultJson) {
        this.aiResultJson = aiResultJson;
    }

    public BigDecimal getAiScore() {
        return aiScore;
    }

    public void setAiScore(BigDecimal aiScore) {
        this.aiScore = aiScore;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean correct) {
        isCorrect = correct;
    }

    public BigDecimal getFinalScore() {
        return finalScore;
    }

    public void setFinalScore(BigDecimal finalScore) {
        this.finalScore = finalScore;
    }

    public JudgeSource getJudgeSource() {
        return judgeSource;
    }

    public void setJudgeSource(JudgeSource judgeSource) {
        this.judgeSource = judgeSource;
    }

    public String getJudgeReason() {
        return judgeReason;
    }

    public void setJudgeReason(String judgeReason) {
        this.judgeReason = judgeReason;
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

    public QuestionBank getQuestion() {
        return question;
    }

    public void setQuestion(QuestionBank question) {
        this.question = question;
    }

    public enum QuestionType {
        SINGLE, MULTI, FILL, SHORT, DRAWING
    }

    public enum JudgeSource {
        AI, MANUAL
    }

    public String getFormattedUserAnswer() {
        if (this.userAnswerJson == null || this.userAnswerJson.trim().isEmpty() || "{}".equals(this.userAnswerJson.trim())) {
            return "未作答";
        }
        
        // DRAWING 类型特殊处理
        if (this.questionType == QuestionType.DRAWING) {
            try {
                Gson gson = new Gson();
                JsonObject jsonObject = gson.fromJson(this.userAnswerJson, JsonObject.class);
                if (jsonObject != null && jsonObject.has("imageUrls")) {
                    JsonElement imageUrlsElement = jsonObject.get("imageUrls");
                    if (imageUrlsElement != null && imageUrlsElement.isJsonArray()) {
                        List<String> urls = gson.fromJson(imageUrlsElement, new TypeToken<List<String>>() {}.getType());
                        if (urls != null && !urls.isEmpty()) {
                            return "已提交 " + urls.size() + " 张图片";
                        }
                    }
                }
                return "未上传图片";
            } catch (Exception e) {
                return "数据格式错误";
            }
        }
        
        try {
            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(this.userAnswerJson, JsonObject.class);

            if (jsonObject == null) {
                return "未作答";
            }

            if (jsonObject.has("answer")) {
                JsonElement answerElement = jsonObject.get("answer");
                if (answerElement != null && !answerElement.isJsonNull()) {
                    return answerElement.getAsString();
                }
            }

            if (jsonObject.has("answers")) {
                JsonElement answersElement = jsonObject.get("answers");
                if (answersElement != null && answersElement.isJsonArray()) {
                    List<String> answers = gson.fromJson(answersElement, new TypeToken<List<String>>() {}.getType());
                    if (answers != null && !answers.isEmpty()) {
                        return String.join(", ", answers);
                    }
                }
            }
            return this.userAnswerJson;
        } catch (JsonSyntaxException e) {
            return this.userAnswerJson;
        } catch (Exception e) {
            return "解析错误";
        }
    }
}
