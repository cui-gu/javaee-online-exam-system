package com.example.exam.controller;

import com.example.exam.domain.ExamPaper;
import com.example.exam.domain.Role;
import com.example.exam.domain.UserAccount;
import com.example.exam.dto.ExamPaperDTO;
import com.example.exam.service.ExamService;
import com.example.exam.support.SessionAttributes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final ExamService examService;

    public DashboardController(ExamService examService) {
        this.examService = examService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        UserAccount current = (UserAccount) session.getAttribute(SessionAttributes.CURRENT_USER);
        List<ExamPaperDTO> paperDTOs = prepareExamPaperDTOs(session);
        Map<String, Object> stats = new HashMap<>();

        if (current != null && current.getRole() == Role.ADMIN) {
            long publishedCount = paperDTOs.stream().filter(p -> p.getPublishStatus() == ExamPaper.PublishStatus.PUBLISHED).count();
            long draftCount = paperDTOs.stream().filter(p -> p.getPublishStatus() == ExamPaper.PublishStatus.DRAFT).count();
            long totalAttempts = examService.listAllAttempts().size();

            stats.put("publishedExams", publishedCount);
            stats.put("draftExams", draftCount);
            stats.put("totalAttempts", totalAttempts);

        } else if (current != null && current.getRole() == Role.STUDENT) {
            List<com.example.exam.domain.ExamAttempt> finishedExams = examService.listAttemptsByUser(current.getId());
            long finishedExamsCount = finishedExams.size();
            long upcomingExamsCount = paperDTOs.stream()
                    .filter(p -> p.getPublishStatus() == ExamPaper.PublishStatus.PUBLISHED && !p.isHasTaken())
                    .count();

            BigDecimal avgScore = BigDecimal.ZERO;
            if (!finishedExams.isEmpty()) {
                BigDecimal totalScore = finishedExams.stream()
                        .map(com.example.exam.domain.ExamAttempt::getTotalScore)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                avgScore = totalScore.divide(new BigDecimal(finishedExamsCount), 2, java.math.RoundingMode.HALF_UP);
            }

            stats.put("upcomingExams", upcomingExamsCount);
            stats.put("finishedExams", finishedExamsCount);
            stats.put("avgScore", avgScore);
        }

        model.addAttribute("stats", stats);
        model.addAttribute("recommendPapers", paperDTOs);
        model.addAttribute("currentUser", current);
        return "dashboard";
    }

    @GetMapping("/exam/list")
    public String examList(Model model, HttpSession session) {
        List<ExamPaperDTO> paperDTOs = prepareExamPaperDTOs(session);
        model.addAttribute("examPapers", paperDTOs);
        return "exam-list";
    }

    private List<ExamPaperDTO> prepareExamPaperDTOs(HttpSession session) {
        UserAccount currentUser = (UserAccount) session.getAttribute(SessionAttributes.CURRENT_USER);
        Long userId = (currentUser != null) ? currentUser.getId() : null;

        List<ExamPaper> papers = examService.listExamPapers();
        List<ExamPaperDTO> paperDTOs = new ArrayList<>();

        for (ExamPaper paper : papers) {
            ExamPaperDTO dto = new ExamPaperDTO();
            dto.setId(paper.getId());
            dto.setTitle(paper.getTitle());
            dto.setDescription(paper.getDescription());
            dto.setTotalScore(paper.getTotalScore());
            dto.setDurationMinutes(paper.getDurationMinutes());
            dto.setPublishStatus(paper.getPublishStatus());
            dto.setCreatorId(paper.getCreatorId());

            if (paper.getStartTime() != null) {
                dto.setStartTime(Date.from(paper.getStartTime().atZone(ZoneId.systemDefault()).toInstant()));
            }
            if (paper.getEndTime() != null) {
                dto.setEndTime(Date.from(paper.getEndTime().atZone(ZoneId.systemDefault()).toInstant()));
            }

            if (userId != null && currentUser.getRole() == Role.STUDENT) {
                dto.setHasTaken(examService.hasUserAttemptedPaper(userId, paper.getId()));
            }
            paperDTOs.add(dto);
        }
        return paperDTOs;
    }

    @GetMapping("/exam/{paperId}")
    public String examDetail(@PathVariable("paperId") Long paperId, Model model) {
        model.addAttribute("paper", examService.getExamPaper(paperId));
        return "exam-detail";
    }



    @GetMapping("/records")
    public String recordList(HttpSession session, Model model) {
        UserAccount current = (UserAccount) session.getAttribute(SessionAttributes.CURRENT_USER);
        Long userId = current != null ? current.getId() : null;
        model.addAttribute("attempts", userId == null ? List.of() : examService.listAttemptsByUser(userId));
        return "record-list";
    }

    @GetMapping("/grades")
    public String gradeManagement(Model model, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/dashboard";
        }
        List<com.example.exam.domain.ExamAttempt> attempts = examService.listAllAttempts();
        List<com.example.exam.dto.ExamAttemptDTO> attemptDTOs = new java.util.ArrayList<>();
        for (com.example.exam.domain.ExamAttempt attempt : attempts) {
            com.example.exam.dto.ExamAttemptDTO dto = new com.example.exam.dto.ExamAttemptDTO();
            dto.setId(attempt.getId());
            dto.setPaper(attempt.getPaper());
            dto.setUser(attempt.getUser());
            dto.setStatus(attempt.getStatus());
            dto.setTotalScore(attempt.getTotalScore());
            if (attempt.getSubmitTime() != null) {
                dto.setSubmitTime(Date.from(attempt.getSubmitTime().atZone(ZoneId.systemDefault()).toInstant()));
            }
            attemptDTOs.add(dto);
        }
        model.addAttribute("attempts", attemptDTOs);
        return "grade-management";
    }

    @GetMapping("/records/{attemptId}")
    public String recordDetail(@PathVariable("attemptId") Long attemptId, Model model) {
        model.addAttribute("attempt", examService.getAttempt(attemptId));
        model.addAttribute("answers", examService.listAnswers(attemptId));
        model.addAttribute("invigilateLogs", examService.listInvigilateLogs(attemptId));
        return "record-detail";
    }

    @GetMapping("/exam/new")
    public String newExam(Model model, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/exam/list";
        }
        ExamPaper paper = new ExamPaper();
        paper.setPublishStatus(ExamPaper.PublishStatus.DRAFT);
        prepareExamForm(model, paper);
        return "exam-form";
    }

    @GetMapping("/exam/{paperId}/edit")
    public String editExam(@PathVariable("paperId") Long paperId, Model model, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/exam/" + paperId;
        }
        ExamPaper paper = examService.getExamPaper(paperId);
        if (paper == null) {
            return "redirect:/exam/list";
        }
        prepareExamForm(model, paper);
        return "exam-form";
    }

    @PostMapping("/exam/save")
    public String saveExam(ExamPaper paper,
                           @RequestParam(value = "questionIds", required = false) List<Long> questionIds,
                           HttpServletRequest request,
                           HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/exam/list";
        }
        Map<Long, BigDecimal> scoreMap = new HashMap<>();
        if (questionIds != null) {
            for (Long qId : questionIds) {
                String rawScore = request.getParameter("scores_" + qId);
                BigDecimal score = parseScore(rawScore);
                scoreMap.put(qId, score);
            }
        }
        ExamPaper saved = examService.saveExamPaper(paper, scoreMap);
        return "redirect:/exam/" + saved.getId();
    }

    private void prepareExamForm(Model model, ExamPaper paper) {
        model.addAttribute("paper", paper);
        model.addAttribute("publishStatuses", examService.listPublishStatuses());
        model.addAttribute("allQuestions", examService.listSelectableQuestions(paper));
    }

    private boolean isAdmin(HttpSession session) {
        UserAccount current = (UserAccount) session.getAttribute(SessionAttributes.CURRENT_USER);
        return current != null && current.getRole() == Role.ADMIN;
    }

    private BigDecimal parseScore(String rawScore) {
        if (!StringUtils.hasText(rawScore)) {
            return BigDecimal.ONE;
        }
        try {
            return new BigDecimal(rawScore);
        } catch (NumberFormatException ex) {
            return BigDecimal.ONE;
        }
    }
}
