<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="includes/header.jspf" %>

<div class="container">
    <div class="card">
        <h2>${attempt.paper.title} - 成绩详情</h2>
        <p>试卷总分：${attempt.paper.totalScore}</p>
        <p>学生得分：<strong>${attempt.totalScore}</strong>（AI：${attempt.aiScore}，人工：${attempt.manualAdjust}）</p>
        <p>提交时间：${attempt.submitTime}</p>
    </div>

    <form action="${pageContext.request.contextPath}/grades/update-scores" method="post">
        <input type="hidden" name="attemptId" value="${attempt.id}"/>
        <div class="card">
            <div style="display: flex; justify-content: space-between; align-items: center;">
                <h3>题目明细</h3>
                <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                    <button type="submit" class="btn btn-primary">保存修改</button>
                </c:if>
            </div>
            <table class="table">
                <thead>
                <tr>
                    <th>#</th>
                    <th>题干</th>
                    <th>作答</th>
                    <th>正确答案</th>
                    <th>得分</th>
                    <th>判题说明</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${answers}" var="answer" varStatus="idx">
                    <tr>
                        <td>${idx.index + 1}</td>
                        <td>${answer.question.stem}</td>
                        <td>
                            <c:choose>
                                <c:when test="${answer.question.questionType.name() == 'DRAWING'}">
                                    <c:choose>
                                        <c:when test="${empty answer.userAnswerJson or answer.userAnswerJson == '{}'}">
                                            <span style="color: var(--muted);">未作答</span>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="drawing-answer-display">
                                                <div id="drawing-images-${answer.id}" class="drawing-images-container"></div>
                                                <script>
                                                    (function() {
                                                        try {
                                                            const answerData = JSON.parse('${answer.userAnswerJson}');
                                                            const container = document.getElementById('drawing-images-${answer.id}');
                                                            if (answerData.imageUrls && answerData.imageUrls.length > 0) {
                                                                answerData.imageUrls.forEach(url => {
                                                                    const img = document.createElement('img');
                                                                    img.src = url;
                                                                    img.className = 'drawing-thumbnail';
                                                                    img.onclick = function() { window.open(url, '_blank'); };
                                                                    container.appendChild(img);
                                                                });
                                                            } else {
                                                                container.innerHTML = '<span style="color: var(--muted);">未上传图片</span>';
                                                            }
                                                        } catch(e) {
                                                            console.error('解析绘图答案失败:', e);
                                                            document.getElementById('drawing-images-${answer.id}').innerHTML = '<span style="color: var(--muted);">数据格式错误</span>';
                                                        }
                                                    })();
                                                </script>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </c:when>
                                <c:otherwise>
                                    ${answer.formattedUserAnswer}
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>${answer.question.formattedCorrectAnswer}</td>
                        <td>
                            <c:choose>
                                <c:when test="${sessionScope.currentUser.role == 'ADMIN'}">
                                    <input type="hidden" name="scores[${idx.index}].answerId" value="${answer.id}"/>
                                    <input type="number" name="scores[${idx.index}].score" value="${answer.finalScore}" class="form-control" step="0.1" style="width: 80px;"/>
                                </c:when>
                                <c:otherwise>
                                    ${answer.finalScore}
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${answer.judgeSource.name() == 'MANUAL' and answer.question.questionType.name() == 'DRAWING'}">
                                    <span style="color: var(--warning);">等待人工评分</span>
                                </c:when>
                                <c:otherwise>
                                    ${answer.judgeReason}
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </form>

    <div class="card">
        <h3>监考记录</h3>
        <ul class="timeline">
            <c:forEach items="${invigilateLogs}" var="log">
                <li>
                    <strong>${log.eventType}</strong> - ${log.eventDetail}
                    <div style="color: var(--muted);">${log.occurredAt}</div>
                </li>
            </c:forEach>
        </ul>
    </div>
</div>

<style>
    .drawing-answer-display {
        max-width: 100%;
    }
    
    .drawing-images-container {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
    }
    
    .drawing-thumbnail {
        width: 100px;
        height: 100px;
        object-fit: cover;
        border: 2px solid var(--border);
        border-radius: 4px;
        cursor: pointer;
        transition: transform 0.2s;
    }
    
    .drawing-thumbnail:hover {
        transform: scale(1.05);
        border-color: var(--primary);
    }
</style>

<%@ include file="includes/footer.jspf" %>
