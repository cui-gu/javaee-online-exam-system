<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="includes/header.jspf" %>

<div class="container">
    <div class="card" style="max-width: 720px; margin: 0 auto;">
        <h2>${empty question ? "新增题目" : "编辑题目"}</h2>
        <form method="post" action="${pageContext.request.contextPath}/question/save">
            <input type="hidden" name="id" value="${question.id}"/>
            <div style="margin-bottom: 16px;">
                <label>题干</label>
                <textarea name="stem" rows="3" style="width: 100%; border-radius: 8px; border: 1px solid var(--border); padding: 10px;" required>${question.stem}</textarea>
            </div>
            <div style="display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap;">
                <div style="flex: 1;">
                    <label>题型</label>
                    <select name="questionType" style="width: 100%; padding: 10px; border-radius: 8px; border: 1px solid var(--border);" required>
                        <c:forEach items="${questionTypes}" var="type">
                            <option value="${type}" <c:if test="${question.questionType == type}">selected</c:if>>${type}</option>
                        </c:forEach>
                    </select>
                </div>
                <div style="flex: 1;">
                    <label>难度</label>
                    <select name="difficulty" style="width: 100%; padding: 10px; border-radius: 8px; border: 1px solid var(--border);" required>
                        <c:forEach items="${difficulties}" var="d">
                            <option value="${d}" <c:if test="${question.difficulty == d}">selected</c:if>>${d}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div style="margin-bottom: 16px;">
                <label>分类</label>
                <input type="text" name="category" value="${question.category}" style="width: 100%; padding: 10px; border-radius: 8px; border: 1px solid var(--border);"/>
            </div>
            <div style="margin-bottom: 16px;">
                <label>选项（JSON）</label>
                <textarea name="optionsJson" rows="3" style="width: 100%; border-radius: 8px; border: 1px solid var(--border); padding: 10px;">${question.optionsJson}</textarea>
            </div>
            <div style="margin-bottom: 16px;">
                <label>标准答案（JSON）</label>
                <textarea name="answerJson" rows="3" style="width: 100%; border-radius: 8px; border: 1px solid var(--border); padding: 10px;" required>${question.answerJson}</textarea>
            </div>
            <div style="margin-bottom: 16px;">
                <label>解析</label>
                <textarea name="analysis" rows="3" style="width: 100%; border-radius: 8px; border: 1px solid var(--border); padding: 10px;">${question.analysis}</textarea>
            </div>
            <button class="btn btn-primary" type="submit">保存</button>
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/question/list">返回</a>
        </form>
    </div>
</div>

<%@ include file="includes/footer.jspf" %>
