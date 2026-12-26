<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="includes/header.jspf" %>

<div class="container">
    <div class="card" style="display: flex; justify-content: space-between; align-items: center;">
        <h2 style="margin: 0;">题库管理</h2>
        <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/question/new">新增题目</a>
        </c:if>
    </div>

    <div class="card">
        <form method="get" action="${pageContext.request.contextPath}/question/list" style="display: flex; gap: 12px; flex-wrap: wrap;">
            <input type="text" name="keyword" placeholder="关键词" value="${param.keyword}" style="flex: 1; padding: 10px; border: 1px solid var(--border); border-radius: 8px;"/>
            <select name="type" style="padding: 10px; border-radius: 8px; border: 1px solid var(--border);">
                <option value="">全部题型</option>
                <c:forEach items="${questionTypes}" var="type">
                    <option value="${type}" <c:if test="${param.type == type}">selected</c:if>>${type}</option>
                </c:forEach>
            </select>
            <button class="btn btn-outline" type="submit">筛选</button>
        </form>

        <table class="table">
            <thead>
            <tr>
                <th>ID</th>
                <th>题干</th>
                <th>题型</th>
                <th>难度</th>
                <th>分类</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${questions}" var="q">
                <tr>
                    <td>${q.id}</td>
                    <td>${q.stem}</td>
                    <td>${q.questionType}</td>
                    <td>${q.difficulty}</td>
                    <td>${q.category}</td>
                    <td>
                        <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                            <a href="${pageContext.request.contextPath}/question/edit?id=${q.id}" class="btn btn-primary">编辑</a>
                            <a href="${pageContext.request.contextPath}/question/delete?id=${q.id}" class="btn btn-danger" onclick="return confirm('确定要删除这道题目吗？');">删除</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="includes/footer.jspf" %>
