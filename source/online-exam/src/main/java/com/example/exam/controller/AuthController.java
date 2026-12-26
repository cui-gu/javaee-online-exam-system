package com.example.exam.controller;

import com.example.exam.domain.StudentProfile;
import com.example.exam.domain.UserAccount;
import com.example.exam.service.UserService;
import com.example.exam.support.SessionAttributes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping({"/", "/login"})
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam("username") String username,
                          @RequestParam("password") String password,
                          HttpServletRequest request,
                          Model model) {
        System.out.println("========================================");
        System.out.println("=== Login Request ===");
        System.out.println("Username: " + username);
        System.out.println("Password length: " + (password != null ? password.length() : 0));
        System.out.println("Request URL: " + request.getRequestURL());
        
        try {
            System.out.println("Calling userService.login()...");
            UserAccount account = userService.login(username, password);
            
            if (account == null) {
                System.out.println("Login failed: Invalid credentials");
                model.addAttribute("error", "用户名或密码错误");
                System.out.println("Returning to login page");
                System.out.println("========================================");
                return "login";
            }
            
            System.out.println("Login successful!");
            System.out.println("User ID: " + account.getId());
            System.out.println("Username: " + account.getUsername());
            System.out.println("Role: " + account.getRole());
            
            HttpSession session = request.getSession(true);
            session.setAttribute(SessionAttributes.CURRENT_USER, account);
            System.out.println("User saved to session");
            System.out.println("Redirecting to dashboard");
            System.out.println("========================================");
            return "redirect:/dashboard";
            
        } catch (Exception e) {
            System.err.println("========================================");
            System.err.println("ERROR in login:");
            System.err.println("Exception type: " + e.getClass().getName());
            System.err.println("Exception message: " + e.getMessage());
            e.printStackTrace();
            System.err.println("========================================");
            model.addAttribute("error", "登录失败: " + e.getMessage());
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam("username") String username,
                             @RequestParam("password") String password,
                             @RequestParam("realName") String realName,
                             @RequestParam(value = "grade", required = false) String grade,
                             Model model) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password) || !StringUtils.hasText(realName)) {
            model.addAttribute("error", "请填写完整信息");
            return "register";
        }
        StudentProfile profile = new StudentProfile();
        profile.setRealName(realName);
        profile.setGrade(grade);
        userService.registerStudent(username, password, profile);
        return "redirect:/login";
    }
}
