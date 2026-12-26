package com.example.exam.controller;

import com.example.exam.domain.ExamAttempt;
import com.example.exam.domain.ExamPaper;
import com.example.exam.domain.UserAccount;
import com.example.exam.domain.ExamAnswer;
import com.example.exam.dto.ExamSubmitRequest;
import com.example.exam.service.ExamService;
import com.example.exam.support.SessionAttributes;
import com.example.exam.service.QuestionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/exam")
public class ExamController {

    private final ExamService examService;
    private final QuestionService questionService;

    public ExamController(ExamService examService, QuestionService questionService) {
        this.examService = examService;
        this.questionService = questionService;
    }

    /**
     * 显示用于创建新试卷的表单页面。
     *
     * @param model Spring MVC 模型，用于向前台传递数据。
     * @return 渲染 paper-form 视图。
     */
    @GetMapping("/generate-form")
    public String showGenerateForm(Model model) {
        model.addAttribute("categories", questionService.findAllCategories());
        model.addAttribute("difficulties", List.of("EASY", "MEDIUM", "HARD"));
        return "paper-form";
    }

    /**
     * 处理试卷生成请求，根据管理员提供的参数自动选题组卷。
     *
     * @param title       试卷标题。
     * @param description 试卷描述。
     * @param category    题目分类。
     * @param difficulty  题目难度。
     * @param totalScore  期望总分。
     * @param startTime   考试开始时间。
     * @param endTime     考试结束时间。
     * @return 操作完成后重定向到试卷列表页。
     */
    @PostMapping("/generate")
    public String generatePaper(@RequestParam("title") String title,
                                @RequestParam("description") String description,
                                @RequestParam("publishStatus") ExamPaper.PublishStatus publishStatus,
                                @RequestParam("category") String category,
                                @RequestParam("difficulty") String difficulty,
                                @RequestParam("totalScore") BigDecimal totalScore,
                                @RequestParam("startTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                                @RequestParam("endTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        Long adminId = 1L; // TODO: 从会话中获取当前登录用户
        examService.generatePaper(title, description, publishStatus, category, difficulty, totalScore, startTime, endTime, adminId);
        return "redirect:/exam/list";
    }

    /**
     * 删除指定的试卷及其所有相关数据（考试记录、答案等）。
     *
     * @param paperId 要删除的试卷ID。
     * @return 操作完成后重定向到试卷列表页。
     */
    @GetMapping("/{paperId}/delete")
    public String deletePaper(@PathVariable("paperId") Long paperId) {
        // TODO: 添加管理员权限校验
        examService.deletePaper(paperId);
        return "redirect:/exam/list";
    }


    /**
     * 学生开始一场新的考试。如果之前已开始但未完成，则会返回之前的考试记录。
     *
     * @param paperId            要开始的试卷ID。
     * @param session            HTTP会话，用于获取当前用户信息。
     * @param redirectAttributes 用于在重定向时传递flash属性（如错误消息）。
     * @return 重定向到具体的考试页面或返回列表页并带上错误提示。
     */
    @GetMapping("/start/{paperId}")
    public String startExam(@PathVariable("paperId") Long paperId, HttpSession session, RedirectAttributes redirectAttributes) {
        UserAccount currentUser = (UserAccount) session.getAttribute(SessionAttributes.CURRENT_USER);
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            Long attemptId = examService.startExam(paperId, currentUser.getId());
            return "redirect:/exam/attempt/" + attemptId;
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/exam/list";
        }
    }

    /**
     * 接收学生提交的答案，并将其传递给服务层进行处理。
     *
     * @param attemptId 考试记录的ID。
     * @param request   包含所有答案的请求体。
     * @return 表示提交成功的字符串 "SUBMITTED"。
     */
    @PostMapping(value = "/attempt/{attemptId}/submit", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public String submit(@PathVariable("attemptId") Long attemptId, @RequestBody ExamSubmitRequest request) {
        System.out.println("--- [SUBMIT_DEBUG] --- Received submission for attempt ID: " + attemptId);
        System.out.println("Payload: " + request.toString());
        List<ExamAnswer> answers = request.getAnswers().stream().map(item -> {
            ExamAnswer answer = new ExamAnswer();
            answer.setQuestionId(item.getQuestionId());
            answer.setQuestionType(ExamAnswer.QuestionType.valueOf(item.getQuestionType()));
            answer.setUserAnswerJson(item.getUserAnswerJson());
            return answer;
        }).collect(Collectors.toList());
        examService.submitAnswers(attemptId, answers, "STUDENT");
        return "SUBMITTED";
    }

    /**
     * 显示一个页面，告知用户他们的试卷已成功提交。
     *
     * @return 渲染 exam-submit-success 视图。
     */
    @GetMapping("/submit-success")
    public String showSubmitSuccessPage() {
        return "exam-submit-success";
    }

    /**
     * 全局异常处理器，用于处理控制器内抛出的 IllegalStateException。
     *
     * @param ex                 捕获到的异常。
     * @param redirectAttributes 用于在重定向时传递flash属性。
     * @return 重定向到指定页面并带上错误提示。
     */
    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalStateException(IllegalStateException ex, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/exam/generate-form";
    }

    /**
     * 显示考试进行中的页面，包含试卷题目和倒计时。
     *
     * @param attemptId 考试记录的ID。
     * @param model     Spring MVC 模型。
     * @param session   HTTP会话。
     * @return 渲染 exam-take 视图。
     */
    @GetMapping("/attempt/{attemptId}")
    public String showExamPage(@PathVariable("attemptId") Long attemptId, Model model, HttpSession session) {
        UserAccount currentUser = (UserAccount) session.getAttribute(SessionAttributes.CURRENT_USER);
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            com.example.exam.dto.ExamPageDTO examData = examService.getExamPageData(attemptId);
            if (!examData.getAttempt().getUserId().equals(currentUser.getId())) {
                return "redirect:/dashboard?error=unauthorized";
            }
            model.addAttribute("examData", examData);
        } catch (IllegalArgumentException e) {
            return "redirect:/dashboard?error=not_found";
        }

        return "exam-take";
    }

    /**
     * 记录防作弊事件，如学生切屏等。
     *
     * @param attemptId 考试记录的ID。
     * @param payload   包含事件类型和详情的请求体。
     * @return 表示记录成功的字符串 "LOGGED"。
     */
    @PostMapping("/attempt/{attemptId}/log-invigilate")
    @ResponseBody
    public String logInvigilateEvent(@PathVariable("attemptId") Long attemptId, @RequestBody Map<String, String> payload) {
        examService.logInvigilateEvent(attemptId, payload.get("eventType"), payload.get("eventDetail"));
        return "LOGGED";
    }

    /**
     * 显示考试结果页面，包含得分、答案详情等。
     *
     * @param attemptId 考试记录的ID。
     * @param model     Spring MVC 模型。
     * @param session   HTTP会话。
     * @return 渲染 exam-result 视图。
     */
    @GetMapping("/attempt/{attemptId}/result")
    public String showExamResult(@PathVariable("attemptId") Long attemptId, Model model, HttpSession session) {
        UserAccount currentUser = (UserAccount) session.getAttribute(SessionAttributes.CURRENT_USER);
        if (currentUser == null) {
            return "redirect:/login";
        }

        ExamAttempt attempt = examService.getAttempt(attemptId);
        if (attempt == null || !attempt.getUserId().equals(currentUser.getId())) {
            return "redirect:/dashboard?error=not_found";
        }

        List<ExamAnswer> answers = examService.listAnswers(attemptId);
        ExamPaper paper = examService.prepareExamForView(attempt.getPaperId());

        model.addAttribute("attempt", attempt);
        model.addAttribute("answers", answers);
        model.addAttribute("paper", paper);

        if (attempt.getSubmitTime() != null) {
            model.addAttribute("submitTimeAsDate", java.util.Date.from(attempt.getSubmitTime().atZone(java.time.ZoneId.systemDefault()).toInstant()));
        }

        return "exam-result";
    }
}
