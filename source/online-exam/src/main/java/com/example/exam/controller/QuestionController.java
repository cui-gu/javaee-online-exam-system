package com.example.exam.controller;

import com.example.exam.domain.QuestionBank;
import com.example.exam.domain.Role;
import com.example.exam.domain.UserAccount;
import com.example.exam.service.QuestionService;
import com.example.exam.support.SessionAttributes;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/question")
public class QuestionController {

    private static final Logger log = LoggerFactory.getLogger(QuestionController.class);

    private static final List<String> QUESTION_TYPES = List.of("SINGLE", "MULTI", "FILL", "SHORT", "DRAWING");
    private static final List<String> DIFFICULTIES = List.of("EASY", "MEDIUM", "HARD");

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    /**
     * 向模型中添加所有可用的题目类型。
     */
    @ModelAttribute("questionTypes")
    public List<String> questionTypes() {
        return QUESTION_TYPES;
    }

    /**
     * 向模型中添加所有可用的题目难度。
     */
    @ModelAttribute("difficulties")
    public List<String> difficulties() {
        return DIFFICULTIES;
    }

    /**
     * 显示题库题目列表，支持按关键字和类型进行筛选。
     *
     * @param keyword 搜索关键字。
     * @param type    题目类型筛选。
     * @param model   Spring MVC 模型。
     * @return 渲染 question-list 视图。
     */
    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String type,
                       Model model) {
        log.info("Fetching question list for keyword: '{}' and type: '{}'", keyword, type);
        try {
            List<QuestionBank> questions = questionService.listQuestions(keyword, type);
            model.addAttribute("questions", questions);
            model.addAttribute("keyword", keyword);
            model.addAttribute("type", type);
            log.info("Successfully fetched {} questions.", questions.size());
            return "question-list";
        } catch (Exception e) {
            log.error("Error fetching question list", e);
            return "error"; // Redirect to a generic error page
        }
    }

    /**
     * 显示用于新建或编辑题目的表单。
     *
     * @param id      要编辑的题目ID（可选，为空则表示新建）。
     * @param model   Spring MVC 模型。
     * @param session HTTP会话，用于权限校验。
     * @return 渲染 question-form 视图。
     */
    @GetMapping({"/new", "/edit"})
    public String form(@RequestParam(required = false) Long id, Model model, HttpSession session) {
        System.out.println("========================================");
        System.out.println("=== Question Form Request ===");
        System.out.println("Request type: " + (id == null ? "NEW" : "EDIT"));
        System.out.println("Question ID: " + id);
        
        try {
            if (!isAdmin(session)) {
                System.out.println("ERROR: User is not admin, redirecting");
                System.out.println("========================================");
                return "redirect:/question/list";
            }
            
            System.out.println("User is admin, proceeding...");
            
            QuestionBank question = questionService.getQuestion(id);
            
            if (question == null) {
                System.out.println("Creating new question");
                question = new QuestionBank();
                question.setQuestionType(QuestionBank.QuestionType.SINGLE);
                question.setDifficulty("EASY");
            } else {
                System.out.println("Loaded question:");
                System.out.println("  - ID: " + question.getId());
                System.out.println("  - Category: " + question.getCategory());
                System.out.println("  - Type: " + question.getQuestionType());
                System.out.println("  - Stem length: " + (question.getStem() != null ? question.getStem().length() : 0));
            }
            
            model.addAttribute("question", question);
            System.out.println("Rendering question-form");
            System.out.println("========================================");
            return "question-form";
            
        } catch (Exception e) {
            System.err.println("========================================");
            System.err.println("ERROR in question form:");
            e.printStackTrace();
            System.err.println("========================================");
            throw e;
        }
    }

    /**
     * 保存（新建或更新）一道题目。
     *
     * @param question 从表单绑定的题目对象。
     * @param session  HTTP会话，用于权限校验。
     * @return 重定向到题目列表页。
     */
    @PostMapping("/save")
    public String save(QuestionBank question, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/question/list";
        }
        questionService.saveQuestion(question);
        return "redirect:/question/list";
    }

    /**
     * 删除一道题目。
     *
     * @param id      要删除的题目ID。
     * @param session HTTP会话，用于权限校验。
     * @return 重定向到题目列表页。
     */
    @GetMapping("/delete")
    public String delete(@RequestParam Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/question/list";
        }
        questionService.deleteQuestion(id);
        return "redirect:/question/list";
    }

    /**
     * 检查当前会话中的用户是否为管理员。
     *
     * @param session HTTP会话。
     * @return 如果是管理员则返回 true，否则返回 false。
     */
    private boolean isAdmin(HttpSession session) {
        UserAccount current = (UserAccount) session.getAttribute(SessionAttributes.CURRENT_USER);
        return current != null && current.getRole() == Role.ADMIN;
    }
}
