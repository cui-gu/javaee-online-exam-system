<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<html>
<head>
    <title>错误</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            text-align: center;
            padding-top: 50px;
            background-color: #f2f2f2;
        }
        .error-container {
            background-color: #fff;
            border: 1px solid #ddd;
            display: inline-block;
            padding: 40px;
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        }
        h1 {
            color: #d9534f;
        }
        p {
            color: #555;
            font-size: 1.2em;
        }
    </style>
</head>
<body>
    <div class="error-container">
        <h1>服务器出错了</h1>
        <p>很抱歉，服务器遇到了一些意外情况，我们正在处理。</p>
        <p>您可以稍后重试，或者返回首页。</p>
        <a href="${pageContext.request.contextPath}/">返回首页</a>
    </div>
</body>
</html>
