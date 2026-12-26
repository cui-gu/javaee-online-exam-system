package com.example.exam.controller;

import com.example.exam.domain.Role;

import com.example.exam.domain.StudentProfile;
import com.example.exam.domain.UserAccount;
import com.example.exam.mapper.StudentProfileMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.springframework.stereotype.Controller;

import java.text.SimpleDateFormat;
import java.util.Date;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final StudentProfileMapper studentProfileMapper;
    private final com.example.exam.mapper.ExamAttemptMapper examAttemptMapper;

    public ProfileController(StudentProfileMapper studentProfileMapper, com.example.exam.mapper.ExamAttemptMapper examAttemptMapper) {
        this.studentProfileMapper = studentProfileMapper;
        this.examAttemptMapper = examAttemptMapper;
    }

    @GetMapping
    public String showProfile(HttpSession session, Model model) {
        UserAccount currentUser = (UserAccount) session.getAttribute(com.example.exam.support.SessionAttributes.CURRENT_USER);

        System.out.println("--- [DEBUG] Profile Access ---");
        if (currentUser != null) {
            System.out.println("User from session: " + currentUser.getUsername() + ", Role: " + currentUser.getRole());
        } else {
            System.out.println("User from session: null");
        }
        System.out.println("----------------------------");

        if (currentUser == null || currentUser.getRole() != Role.STUDENT) {
            return "redirect:/login";
        }

        StudentProfile studentProfile = studentProfileMapper.findByUserId(currentUser.getId());
        if (studentProfile == null) {
            System.out.println("[DEBUG] Student profile NOT FOUND for user ID: " + currentUser.getId());
            studentProfile = new StudentProfile();
        } else {
            System.out.println("[DEBUG] Student profile FOUND for user ID: " + currentUser.getId());
            System.out.println("[DEBUG] Raw stats_json from DB: " + studentProfile.getStatsJson());
            System.out.println("[DEBUG] Raw preferences from DB: " + studentProfile.getPreferences());
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("student", studentProfile);

        // --- 新增：解析JSON并放入model ---
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        if (studentProfile != null && studentProfile.getStatsJson() != null && !studentProfile.getStatsJson().isEmpty()) {
            try {
                Gson gson = new Gson();
                java.lang.reflect.Type mapType = new TypeToken<java.util.Map<String, Object>>() {}.getType();
                stats = gson.fromJson(studentProfile.getStatsJson(), mapType);

                // --- 新增：手动转换日期字符串为 Date 对象 ---
                if (stats.containsKey("last_active_date")) {
                    String dateStr = (String) stats.get("last_active_date");
                    try {
                        Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
                        stats.put("last_active_date", date);
                    } catch (java.text.ParseException pe) {
                        System.err.println("[ERROR] Failed to parse date string: " + dateStr);
                        stats.remove("last_active_date"); // 解析失败则移除，避免前端报错
                    }
                }
                // --- 新增结束 ---

                System.out.println("[DEBUG] Parsed stats_json with Gson (after date conversion): " + stats);
            } catch (Exception e) {
                System.err.println("[ERROR] Failed to parse stats_json with Gson: " + e.getMessage());
                // 即使解析失败，也传递一个空的map，避免前端出错
            }
        }
        model.addAttribute("stats", stats);
        // --- 新增结束 ---

        // 获取学生的考试历史记录
        java.util.List<com.example.exam.domain.ExamAttempt> examHistory = examAttemptMapper.listByUserId(currentUser.getId());
        model.addAttribute("examHistory", examHistory);

        // 在后端使用 BigDecimal 精确计算平均分
        double averageScore = 0.0;
        if (examHistory != null && !examHistory.isEmpty()) {
            java.math.BigDecimal totalScore = java.math.BigDecimal.ZERO;
            int scoredAttempts = 0;
            for (com.example.exam.domain.ExamAttempt attempt : examHistory) {
                if (attempt.getTotalScore() != null) {
                    totalScore = totalScore.add(attempt.getTotalScore());
                    scoredAttempts++;
                }
            }
            if (scoredAttempts > 0) {
                java.math.BigDecimal divisor = new java.math.BigDecimal(scoredAttempts);
                averageScore = totalScore.divide(divisor, 1, java.math.RoundingMode.HALF_UP).doubleValue();
            }
        }
        model.addAttribute("averageScore", averageScore);

        return "profile";
    }
}
