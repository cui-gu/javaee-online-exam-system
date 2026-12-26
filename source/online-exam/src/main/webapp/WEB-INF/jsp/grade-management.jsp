<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="includes/header.jspf" %>

<div class="container">
    <div class="card">
        <h2>成绩管理</h2>
        <p>在这里，您可以查看所有学员的考试记录、成绩并进行统计分析。</p>
    </div>

    <div class="card">
        <table class="table">
            <thead>
                <tr>
                    <th>学员ID</th>
                    <th>试卷标题</th>
                    <th>状态</th>
                    <th>总得分</th>
                    <th>提交时间</th>
                    <th>操作</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${attempts}" var="attempt">
                    <tr>
                        <td>${attempt.user.username}</td>
                        <td>${attempt.paper.title}</td>
                        <td>
                            <span class="badge status-${attempt.status.name().toLowerCase()}">${attempt.status.name()}</span>
                        </td>
                        <td>
                            <fmt:formatNumber value="${attempt.totalScore}" maxFractionDigits="2"/>
                        </td>
                        <td>
                            <fmt:formatDate value="${attempt.submitTime}" pattern="yyyy-MM-dd HH:mm"/>
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/records/${attempt.id}" class="btn btn-outline">查看答卷</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty attempts}">
                    <tr>
                        <td colspan="6" style="text-align: center;">暂无任何考试记录。</td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="includes/footer.jspf" %>
