<%@ include file="includes/header.jspf" %>
<div class="container">
    <div class="card" style="max-width: 480px; margin: 40px auto;">
        <h2>登录</h2>
        <form method="post" action="${pageContext.request.contextPath}/login">
            <div style="margin-bottom: 16px;">
                <label>用户名</label>
                <input type="text" name="username" style="width: 100%; padding: 10px; border: 1px solid var(--border); border-radius: 8px;" required/>
            </div>
            <div style="margin-bottom: 16px;">
                <label>密码</label>
                <input type="password" name="password" style="width: 100%; padding: 10px; border: 1px solid var(--border); border-radius: 8px;" required/>
            </div>
            <button class="btn btn-primary" type="submit">登录</button>
        </form>
    </div>
</div>
<%@ include file="includes/footer.jspf" %>
