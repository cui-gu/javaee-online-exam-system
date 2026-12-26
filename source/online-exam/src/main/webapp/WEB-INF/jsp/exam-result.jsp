<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="includes/header.jspf" %>

<div class="container">
    <div class="card">
        <h2>${paper.title} - 考试结果</h2>
        <hr>
        <c:choose>
            <c:when test="${attempt.status == 'IN_PROGRESS' || (attempt.status == 'FINISHED' && attempt.totalScore == 0 && attempt.aiScore > 0)}">
                <div class="alert alert-info">
                    <h4>判题中...</h4>
                    <p>您的试卷正在由 AI 进行评分，请稍候。页面将自动刷新以获取最新结果。</p>
                </div>
                <script>
                    setTimeout(() => {
                        window.location.reload();
                    }, 5000); // 5秒后自动刷新
                </script>
            </c:when>
            <c:otherwise>
                <div class="result-summary">
                    <p><strong>最终得分:</strong> <span class="score">${attempt.totalScore} / ${paper.totalScore}</span></p>
                    <p><strong>提交时间:</strong> 
                        <c:if test="${not empty attempt.submitTime}">
                            <fmt:formatDate value="${submitTimeAsDate}" pattern="yyyy-MM-dd HH:mm:ss"/>
                        </c:if>
                        <c:if test="${empty attempt.submitTime}">
                            N/A
                        </c:if>
                    </p>
                    <c:if test="${not empty attempt.feedback}">
                        <p><strong>教师评语:</strong> ${attempt.feedback}</p>
                    </c:if>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <c:forEach items="${answers}" var="answer" varStatus="idx">
        <div class="card question-result">
            <h4>第 ${idx.index + 1} 题. ${answer.question.questionType} (${answer.finalScore} / ${answer.question.score} 分)</h4>
            <p><strong>题目:</strong> ${answer.question.stem}</p>
            
            <div class="answer-section">
                <strong>你的答案:</strong>
                <div class="user-answer">${answer.userAnswerJson}</div>
            </div>

            <c:if test="${attempt.status != 'IN_PROGRESS'}">
                 <div class="ai-feedback">
                    <strong>AI 判题:</strong>
                    <p>${answer.judgeReason}</p>
                    <c:if test="${not empty answer.question.analysis}">
                        <p><strong>解析:</strong> ${answer.question.analysis}</p>
                    </c:if>
                </div>
            </c:if>
        </div>
    </c:forEach>
</div>

<style>
    .score {
        font-size: 1.5em;
        font-weight: bold;
        color: #007bff;
    }
    .question-result {
        margin-top: 20px;
    }
    .answer-section, .ai-feedback {
        margin-top: 10px;
        padding: 10px;
        border-radius: 5px;
    }
    .user-answer {
        background-color: #f8f9fa;
        border: 1px solid #dee2e6;
        padding: 10px;
        border-radius: 5px;
    }
    .ai-feedback {
        background-color: #e9f7ef;
        border: 1px solid #a6d9b8;
    }
</style>

<%@ include file="includes/footer.jspf" %>
