<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="includes/header.jspf" %>

<div class="container">
    <div class="card">
        <h2>历史成绩</h2>
        <table class="table">
            <thead>
            <tr>
                <th>试卷</th>
                <th>得分</th>
                <th>AI 判题</th>
                <th>提交时间</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${attempts}" var="attempt">
                <tr>
                    <td><c:out value="${attempt.paper.title}"/></td>
                    <td>${attempt.totalScore}</td>
                    <td>${attempt.aiScore}</td>
                    <td>${attempt.submitTime}</td>
                    <td><a class="btn btn-outline" href="${pageContext.request.contextPath}/records/${attempt.id}">查看详情</a></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="includes/footer.jspf" %>
