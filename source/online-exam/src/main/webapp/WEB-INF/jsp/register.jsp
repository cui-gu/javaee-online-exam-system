<%@ include file="includes/header.jspf" %>
<div class="container">
    <div class="card" style="max-width: 520px; margin: 40px auto;">
        <h2>注册学员账号</h2>
        <form method="post" action="${pageContext.request.contextPath}/register">
            <div style="margin-bottom: 16px;">
                <label>用户名</label>
                <input type="text" name="username" value="${param.username}" style="width: 100%; padding: 10px; border: 1px solid var(--border); border-radius: 8px;" required/>
            </div>
            <div style="margin-bottom: 16px;">
                <label>密码</label>
                <input type="password" name="password" style="width: 100%; padding: 10px; border: 1px solid var(--border); border-radius: 8px;" required/>
            </div>
            <div style="margin-bottom: 16px;">
                <label>姓名</label>
                <input type="text" name="realName" style="width: 100%; padding: 10px; border: 1px solid var(--border); border-radius: 8px;" required/>
            </div>
            <div style="margin-bottom: 16px;">
                <label>年级</label>
                <input type="text" name="grade" style="width: 100%; padding: 10px; border: 1px solid var(--border); border-radius: 8px;"/>
            </div>
            <button class="btn btn-primary" type="submit">注册</button>
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/login">返回登录</a>
        </form>
    </div>
</div>
<%@ include file="includes/footer.jspf" %>
