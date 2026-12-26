package com.example.exam.support;

import com.example.exam.domain.Role;
import com.example.exam.domain.UserAccount;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

@Component
public class SecurityInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getServletPath();

        // 放行登录、注册、静态资源等
        if (path.equals("/login") || path.equals("/register") || path.equals("/logout") || path.startsWith("/assets")) {
            return true;
        }

        HttpSession session = request.getSession(false);
        UserAccount currentUser = (session != null) ? (UserAccount) session.getAttribute(SessionAttributes.CURRENT_USER) : null;

        // 如果未登录，重定向到登录页
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        // 任何已登录用户都可以访问 dashboard
        if (path.equals("/dashboard")) {
            return true;
        }

        // 学生只能访问考试相关路径和 dashboard
                if (currentUser.getRole() == Role.STUDENT) {
            if (path.startsWith("/exam/") || path.startsWith("/records") || path.equals("/profile") || path.equals("/analysis")) {
                return true;
            }
        }

        // 管理员可以访问所有页面
                if (currentUser.getRole() == Role.ADMIN) {
            return true;
        }

        // 对于其他所有未授权的访问，重定向到 dashboard
        response.sendRedirect(request.getContextPath() + "/dashboard");
        return false;
    }
}
