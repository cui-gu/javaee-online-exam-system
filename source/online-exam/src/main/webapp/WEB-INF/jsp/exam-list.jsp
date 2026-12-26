<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:useBean id="now" class="java.util.Date" />
<%@ include file="includes/header.jspf" %>

<div class="container">
    <div class="card" style="display: flex; justify-content: space-between; align-items: center;">
        <h2 style="margin: 0;">考试中心</h2>
        <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/exam/new">创建试卷</a>
        </c:if>
    </div>

    <div class="card">
        <table class="table">
            <thead>
            <tr>
                <th>试卷名称</th>
                <th>考试时间</th>
                <th>时长</th>
                <th>状态</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${examPapers}" var="paper">
                <tr>
                    <td>${paper.title}</td>
                    <td>${paper.startTime} ~ ${paper.endTime}</td>
                    <td>${paper.durationMinutes} min</td>
                    <td>
                        <span class="badge">${paper.publishStatus}</span>
                        <br/><small>Taken: ${paper.hasTaken}</small>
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
                            <a href="${pageContext.request.contextPath}/exam/${paper.id}/delete" class="btn btn-danger" onclick="return confirm('确定要删除这份试卷吗？此操作不可恢复。');">删除</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>


<%@ include file="includes/footer.jspf" %>
