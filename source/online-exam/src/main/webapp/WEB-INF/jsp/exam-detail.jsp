<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="includes/header.jspf" %>

<div class="container">
    <div class="card">
        <div style="display: flex; justify-content: space-between; align-items: flex-start; gap: 16px;">
            <div>
                <h2 style="margin: 0;">${paper.title} <span class="badge">${paper.publishStatus}</span></h2>
                <p style="color: var(--muted); margin-top: 8px;">${paper.description}</p>
                <p><strong>总分:</strong> ${paper.totalScore} · <strong>时长:</strong> ${paper.durationMinutes} 分钟</p>
                <p><strong>开始时间:</strong> ${paper.startTime}</p>
                <p><strong>结束时间:</strong> ${paper.endTime}</p>
            </div>
            <div>
                <c:if test="${sessionScope.currentUser.role == 'STUDENT'}">
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/exam/start/${paper.id}" onclick="return confirm('即将进入考试，请确保网络稳定。准备好了吗？');">开始考试</a>
                </c:if>
                <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                    <a class="btn btn-outline" href="${pageContext.request.contextPath}/exam/${paper.id}/edit">编辑试卷</a>
                </c:if>
            </div>
        </div>
    </div>

    <div class="card">
        <h3>题目列表</h3>
        <table class="table">
            <thead>
            <tr>
                <th>#</th>
                <th>题干</th>
                <th>题型</th>
                <th>分值</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${paper.questions}" var="pq" varStatus="idx">
                <tr>
                    <td>${idx.index + 1}</td>
                    <td>${pq.question.stem}</td>
                    <td>${pq.question.questionType}</td>
                    <td>${pq.score}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>


<%@ include file="includes/footer.jspf" %>
