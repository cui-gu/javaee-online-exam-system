package com.example.exam.dto;

import java.util.List;

/**
 * 前端提交考试作答的请求体。
 */
public class ExamSubmitRequest {

    private List<AnswerItem> answers;

    public List<AnswerItem> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerItem> answers) {
        this.answers = answers;
    }

    public static class AnswerItem {
        private Long questionId;
        private String questionType;
        private String userAnswerJson;

        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public String getQuestionType() {
            return questionType;
        }

        public void setQuestionType(String questionType) {
            this.questionType = questionType;
        }

        public String getUserAnswerJson() {
            return userAnswerJson;
        }

        public void setUserAnswerJson(String userAnswerJson) {
            this.userAnswerJson = userAnswerJson;
        }
    }
}
