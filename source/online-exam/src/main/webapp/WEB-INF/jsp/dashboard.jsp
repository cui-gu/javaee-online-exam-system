<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:useBean id="now" class="java.util.Date" />
<%@ include file="includes/header.jspf" %>

<div class="container">
    <div class="card">
        <h2>快速概览</h2>
        <c:if test="${currentUser.role == 'ADMIN'}">
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 16px;">
                <div class="card" style="background: #eef2ff;">
                    <p style="margin: 0; color: var(--muted);">已发布试卷</p>
                    <h3 style="margin: 8px 0;">${stats.publishedExams}</h3>
                </div>
                <div class="card" style="background: #fef9c3;">
                    <p style="margin: 0; color: var(--muted);">草稿试卷</p>
                    <h3 style="margin: 8px 0;">${stats.draftExams}</h3>
                </div>
                <div class="card" style="background: #ecfeff;">
                    <p style="margin: 0; color: var(--muted);">总提交人次</p>
                    <h3 style="margin: 8px 0;">${stats.totalAttempts}</h3>
                </div>
            </div>
        </c:if>
        <c:if test="${currentUser.role == 'STUDENT'}">
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 16px;">
                <div class="card" style="background: #eef2ff;">
                    <p style="margin: 0; color: var(--muted);">待参加考试</p>
                    <h3 style="margin: 8px 0;">${stats.upcomingExams}</h3>
                </div>
                <div class="card" style="background: #ecfeff;">
                    <p style="margin: 0; color: var(--muted);">已完成考试</p>
                    <h3 style="margin: 8px 0;">${stats.finishedExams}</h3>
                </div>
                <div class="card" style="background: #fef9c3;">
                    <p style="margin: 0; color: var(--muted);">平均成绩</p>
                    <h3 style="margin: 8px 0;">${stats.avgScore}</h3>
                </div>
            </div>
        </c:if>
    </div>

    <div class="card">
        <h2>推荐试卷</h2>
        <table class="table">
            <thead>
            <tr>
                <th>试卷名称</th>
                <th>总分</th>
                <th>考试时长</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${recommendPapers}" var="paper">
                <tr>
                    <td>${paper.title}</td>
                    <td>${paper.totalScore}</td>
                    <td>${paper.durationMinutes} min
                        <c:if test="${currentUser.role == 'STUDENT'}">
                            <br/><small>Status: ${paper.publishStatus} | Taken: ${paper.hasTaken}</small>
                        </c:if>
                        <c:if test="${currentUser.role == 'ADMIN'}">
                            <br/><small>Status: ${paper.publishStatus}</small>
                        </c:if>
                    </td>
                    <td>
                        <%-- 学生视图 --%>
                        <c:if test="${sessionScope.currentUser.role == 'STUDENT' and paper.publishStatus == 'PUBLISHED'}">
                            <c:choose>
                                <c:when test="${paper.hasTaken}">
                                    <button class="btn btn-secondary" disabled>已参加</button>
                                </c:when>
                                <c:when test="${paper.endTime != null && now.time > paper.endTime.time}">
                                    <button class="btn btn-secondary" disabled>已过期</button>
                                </c:when>
                                <c:when test="${paper.startTime != null && now.time < paper.startTime.time}">
                                    <button class="btn btn-secondary" disabled>未开始</button>
                                </c:when>
                                <c:otherwise>
                                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/exam/start/${paper.id}" style="font-size: 0.8em; white-space: nowrap;">参加考试</a>
                                </c:otherwise>
                            </c:choose>
                        </c:if>

                        <%-- 管理员视图 --%>
                        <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                            <a href="${pageContext.request.contextPath}/exam/${paper.id}/edit" class="btn btn-outline">编辑</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="includes/footer.jspf" %>
