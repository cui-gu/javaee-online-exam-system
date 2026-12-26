<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="includes/header.jspf" %>

<div class="container">
    <div class="card" style="max-width: 720px; margin: 0 auto;">
        <h2>${empty paper ? "创建试卷" : "编辑试卷"}</h2>
        <form method="post" action="${pageContext.request.contextPath}/exam/save">
            <input type="hidden" name="id" value="${paper.id}"/>
            <div style="margin-bottom: 16px;">
                <label>试卷名称</label>
                <input type="text" name="title" value="${paper.title}" style="width: 100%; padding: 10px; border-radius: 8px; border: 1px solid var(--border);" required/>
            </div>
            <div style="margin-bottom: 16px;">
                <label>描述</label>
                <textarea name="description" rows="3" style="width: 100%; border-radius: 8px; border: 1px solid var(--border); padding: 10px;">${paper.description}</textarea>
            </div>
            <div style="display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap;">
                <div style="flex: 1;">
                    <label>总分</label>
                    <input type="number" name="totalScore" value="${paper.totalScore}" step="0.1" style="width: 100%; padding: 10px; border-radius: 8px; border: 1px solid var(--border);" required/>
                </div>
                <div style="flex: 1;">
                    <label>考试时长（分钟）</label>
                    <input type="number" name="durationMinutes" value="${paper.durationMinutes}" style="width: 100%; padding: 10px; border-radius: 8px; border: 1px solid var(--border);" required/>
                </div>
            </div>
            <div style="display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap;">
                <div style="flex: 1;">
                    <label>开始时间</label>
                    <input type="datetime-local" name="startTime" value="${paper.startTime}" style="width: 100%; padding: 10px; border-radius: 8px; border: 1px solid var(--border);"/>
                </div>
                <div style="flex: 1;">
                    <label>结束时间</label>
                    <input type="datetime-local" name="endTime" value="${paper.endTime}" style="width: 100%; padding: 10px; border-radius: 8px; border: 1px solid var(--border);"/>
                </div>
            </div>
            <div style="margin-bottom: 16px;">
                <label>发布状态</label>
                <select name="publishStatus" style="width: 100%; padding: 10px; border-radius: 8px; border: 1px solid var(--border);" required>
                    <c:forEach items="${publishStatuses}" var="status">
                        <option value="${status}" <c:if test="${paper.publishStatus == status}">selected</c:if>>${status}</option>
                    </c:forEach>
                </select>
            </div>
            <div style="margin-bottom: 16px;">
                <label>题目选择</label>
                <div style="max-height: 240px; overflow: auto; border: 1px solid var(--border); border-radius: 8px; padding: 12px;">
                    <c:forEach items="${allQuestions}" var="question">
                        <label style="display: flex; align-items: center; gap: 8px; margin-bottom: 8px;">
                            <input type="checkbox" name="questionIds" value="${question.id}" <c:if test="${question.selected}">checked</c:if>/>
                            <span>${question.stem}</span>
                            <input type="number" name="scores_${question.id}" value="${question.score}" step="0.5" style="width: 80px; margin-left: auto;" placeholder="分值"/>
                        </label>
                    </c:forEach>
                </div>
            </div>
            <button class="btn btn-primary" type="submit">保存</button>
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/exam/list">返回</a>
        </form>
    </div>
</div>

<%@ include file="includes/footer.jspf" %>
