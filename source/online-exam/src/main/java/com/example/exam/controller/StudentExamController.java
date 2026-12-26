package com.example.exam.controller;

import com.example.exam.domain.ExamAttempt;
import com.example.exam.domain.ExamPaper;
import com.example.exam.domain.UserAccount;
import com.example.exam.service.ExamService;
import com.example.exam.support.SessionAttributes;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/student/exam")
public class StudentExamController {

    private final ExamService examService;

    public StudentExamController(ExamService examService) {
        this.examService = examService;
    }

    @GetMapping("/{paperId}/start")
    public String startExam(@PathVariable("paperId") Long paperId, HttpSession session) {
        UserAccount current = (UserAccount) session.getAttribute(SessionAttributes.CURRENT_USER);
        if (current == null || current.getRole() != com.example.exam.domain.Role.STUDENT) {
            return "redirect:/login";
        }
        Long attemptId = examService.startExam(paperId, current.getId());
        return "redirect:/student/exam/attempt/" + attemptId;
    }

    @GetMapping("/attempt/{attemptId}")
    public String showExamPage(@PathVariable("attemptId") Long attemptId, Model model, HttpSession session) {
        UserAccount currentUser = (UserAccount) session.getAttribute(SessionAttributes.CURRENT_USER);
        ExamAttempt attempt = examService.getAttempt(attemptId);

        if (currentUser == null || attempt == null) {
            return "redirect:/login";
        }

        boolean isStudentOwner = "STUDENT".equals(currentUser.getRole()) && currentUser.getId().equals(attempt.getUserId());
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());

        if (!isStudentOwner && !isAdmin) {
            return "redirect:/login";
        }

        ExamPaper paper = examService.prepareExamForView(attempt.getPaperId());

        model.addAttribute("attempt", attempt);
        model.addAttribute("paper", paper);

        long endTimeMillis = attempt.getStartTime()
                .plusMinutes(paper.getDurationMinutes())
                .atZone(java.time.ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();
        model.addAttribute("endTimeMillis", endTimeMillis);

        return "exam";
    }
}
