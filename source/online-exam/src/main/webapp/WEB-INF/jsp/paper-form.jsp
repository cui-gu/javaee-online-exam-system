<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="includes/header.jspf" %>

<div class="container">
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger">
            ${errorMessage}
        </div>
    </c:if>

    <div class="card">
        <h2>智能组卷</h2>
        <p>请选择组卷参数，系统将从题库中随机抽取符合条件的题目生成试卷。</p>
    </div>

    <div class="card">
        <form method="post" action="${pageContext.request.contextPath}/exam/generate">
            <div class="form-group">
                <label for="title">试卷标题</label>
                <input type="text" id="title" name="title" class="form-control" required>
            </div>

            <div class="form-group">
                <label for="description">试卷描述</label>
                <textarea id="description" name="description" class="form-control" rows="3"></textarea>
            </div>

            <div class="form-group">
                <label for="publishStatus">发布状态</label>
                <select id="publishStatus" name="publishStatus" class="form-control" required>
                    <option value="DRAFT" selected>草稿 (DRAFT)</option>
                    <option value="PUBLISHED">发布 (PUBLISHED)</option>
                </select>
            </div>

            <div class="form-group">
                <label for="category">题目分类 (考试类型)</label>
                <select id="category" name="category" class="form-control" required>
                    <c:forEach items="${categories}" var="category">
                        <option value="${category}">${category}</option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-row">
                <div class="form-group col-md-6">
                    <label for="difficulty">难度等级</label>
                    <select id="difficulty" name="difficulty" class="form-control" required>
                        <c:forEach items="${difficulties}" var="difficulty">
                            <option value="${difficulty}">${difficulty}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group col-md-6">
                    <label for="totalScore">试卷总分</label>
                    <input type="number" id="totalScore" name="totalScore" class="form-control" min="1" value="100" required>
                </div>
            </div>

            <div class="form-row">
                <div class="form-group col-md-6">
                    <label for="startTime">开始时间</label>
                    <input type="datetime-local" id="startTime" name="startTime" class="form-control" required>
                </div>
                <div class="form-group col-md-6">
                    <label for="endTime">结束时间</label>
                    <input type="datetime-local" id="endTime" name="endTime" class="form-control" required>
                </div>
            </div>

            <button type="submit" class="btn btn-primary btn-block">开始组卷</button>
        </form>
    </div>
</div>

<%@ include file="includes/footer.jspf" %>
