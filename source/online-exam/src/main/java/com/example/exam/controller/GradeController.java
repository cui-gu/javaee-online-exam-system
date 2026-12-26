package com.example.exam.controller;

import com.example.exam.dto.ScoreUpdateDTO;
import com.example.exam.service.GradeService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @PostMapping("/grades/update-scores")
    public String updateScores(@RequestParam("attemptId") Long attemptId,
                                 ScoreUpdateDTOListWrapper scoresWrapper) {
        gradeService.updateScores(attemptId, scoresWrapper.getScores());
        return "redirect:/records/" + attemptId;
    }

    // Helper class to bind the list from the form
    public static class ScoreUpdateDTOListWrapper {
        private List<ScoreUpdateDTO> scores;

        public List<ScoreUpdateDTO> getScores() {
            return scores;
        }

        public void setScores(List<ScoreUpdateDTO> scores) {
            this.scores = scores;
        }
    }
}
