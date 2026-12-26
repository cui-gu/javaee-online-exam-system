package com.example.exam.controller;

import com.example.exam.domain.UserAccount;
import com.example.exam.dto.CategoryErrorRateDTO;
import com.example.exam.mapper.ExamAttemptMapper;
import com.example.exam.service.AnalysisService;
import com.example.exam.domain.ExamAttempt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

@Controller
@RequestMapping("/analysis")
public class AnalysisController {

        private final ExamAttemptMapper examAttemptMapper;
    private final AnalysisService analysisService;

        public AnalysisController(ExamAttemptMapper examAttemptMapper, AnalysisService analysisService) {
                this.examAttemptMapper = examAttemptMapper;
        this.analysisService = analysisService;
    }

    @GetMapping
    public String showAnalysis(HttpSession session, Model model) {
        try {
            UserAccount currentUser = (UserAccount) session.getAttribute("currentUser");
            if (currentUser == null || currentUser.getRole() != com.example.exam.domain.Role.STUDENT) {
                return "redirect:/login";
            }

            System.out.println("=== Analysis Page Debug ===");
            System.out.println("User ID: " + currentUser.getId());
            System.out.println("Username: " + currentUser.getUsername());

            // 获取学生的所有考试记录
            List<ExamAttempt> examHistory = examAttemptMapper.listByUserId(currentUser.getId());
            System.out.println("Exam history count: " + (examHistory != null ? examHistory.size() : 0));

            if (examHistory == null) {
                examHistory = new ArrayList<>();
            }

            // 按提交时间升序排序，用于绘制进步曲线
            examHistory = examHistory.stream()
                    .filter(attempt -> attempt.getSubmitTime() != null)
                    .sorted(Comparator.comparing(ExamAttempt::getSubmitTime))
                    .collect(Collectors.toList());

            model.addAttribute("examHistory", examHistory);

            // 使用 GsonBuilder 注册 LocalDateTime 适配器，然后将考试历史转换为 JSON
            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(java.time.LocalDateTime.class, new com.example.exam.support.LocalDateTimeAdapter())
                    .create();
            String examHistoryJson = gson.toJson(examHistory);
            System.out.println("Exam history JSON length: " + examHistoryJson.length());
            model.addAttribute("examHistoryJson", examHistoryJson);

            // 计算统计数据
            if (!examHistory.isEmpty()) {
                List<BigDecimal> scores = examHistory.stream()
                        .map(ExamAttempt::getTotalScore)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                if (!scores.isEmpty()) {
                    BigDecimal maxScore = Collections.max(scores);
                    BigDecimal minScore = Collections.min(scores);
                    BigDecimal sumScores = scores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal avgScore = sumScores.divide(new BigDecimal(scores.size()), 1, RoundingMode.HALF_UP);

                    Map<String, BigDecimal> stats = new HashMap<>();
                    stats.put("maxScore", maxScore);
                    stats.put("minScore", minScore);
                    stats.put("avgScore", avgScore);
                    model.addAttribute("stats", stats);
                    System.out.println("Stats calculated: max=" + maxScore + ", min=" + minScore + ", avg=" + avgScore);
                } else {
                    System.out.println("No valid scores found");
                    model.addAttribute("stats", new HashMap<>());
                }
            } else {
                System.out.println("No exam history");
                model.addAttribute("stats", new HashMap<>());
            }

            // 获取分类错误率
            List<CategoryErrorRateDTO> errorRates = analysisService.getCategoryErrorRates(currentUser.getId());
            System.out.println("Error rates count: " + (errorRates != null ? errorRates.size() : 0));
            
            if (errorRates == null) {
                errorRates = new ArrayList<>();
            }
            model.addAttribute("errorRates", errorRates);

            System.out.println("=== Analysis Page Success ===");
            return "analysis";
            
        } catch (Exception e) {
            System.err.println("=== Analysis Page Error ===");
            e.printStackTrace();
            model.addAttribute("error", "加载学情分析失败: " + e.getMessage());
            model.addAttribute("examHistory", new ArrayList<>());
            model.addAttribute("examHistoryJson", "[]");
            model.addAttribute("stats", new HashMap<>());
            model.addAttribute("errorRates", new ArrayList<>());
            return "analysis";
        }
    }
}
