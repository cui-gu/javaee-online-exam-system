<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh">
<head>
    <meta charset="UTF-8">
    <title>提交成功</title>
    <link rel="stylesheet" href="<c:url value='/css/styles.css'/>">
    <style>
        .container {
            text-align: center;
            padding: 50px;
        }
        .success-icon {
            font-size: 5rem;
            color: #28a745;
        }
        .message {
            margin-top: 20px;
            font-size: 1.5rem;
        }
        .actions {
            margin-top: 30px;
        }
        .actions a {
            margin: 0 15px;
            padding: 10px 20px;
            background-color: #007bff;
            color: white;
            text-decoration: none;
            border-radius: 5px;
        }
    </style>
</head>
<body>
    <%@ include file="includes/header.jspf" %>

    <div class="container">
        <div class="success-icon">&#10004;</div>
        <div class="message">
            <h2>试卷提交成功！</h2>
            <p>AI正在努力判分中，请稍后前往“考试历史”页面查看您的最终成绩(作图题需等待老师手动判分)。</p>
        </div>
        <div class="actions">
            <a href="<c:url value='/exam/list'/>">返回考试中心</a>
            <a href="<c:url value='/records'/>">查看考试历史</a>
        </div>
    </div>

    <%@ include file="includes/footer.jspf" %>
</body>
</html>
