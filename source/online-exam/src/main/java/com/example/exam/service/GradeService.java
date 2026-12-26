package com.example.exam.service;

import com.example.exam.controller.GradeController;
import com.example.exam.dto.ScoreUpdateDTO;
import com.example.exam.mapper.ExamAnswerMapper;
import com.example.exam.mapper.ExamAttemptMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GradeService {

    private final ExamAnswerMapper examAnswerMapper;
    private final ExamAttemptMapper examAttemptMapper;

    public GradeService(ExamAnswerMapper examAnswerMapper, ExamAttemptMapper examAttemptMapper) {
        this.examAnswerMapper = examAnswerMapper;
        this.examAttemptMapper = examAttemptMapper;
    }

    @Transactional
    public void updateScores(Long attemptId, List<ScoreUpdateDTO> scores) {
        if (scores == null) {
            return;
        }

        for (ScoreUpdateDTO scoreDTO : scores) {
            examAnswerMapper.updateScore(scoreDTO.getAnswerId(), scoreDTO.getScore());
        }

        BigDecimal newTotalScore = examAnswerMapper.sumScoresByAttemptId(attemptId);
        if (newTotalScore == null) {
            newTotalScore = BigDecimal.ZERO;
        }

        examAttemptMapper.updateTotalScore(attemptId, newTotalScore);
    }
}
