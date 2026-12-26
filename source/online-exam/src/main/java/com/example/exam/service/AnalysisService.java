package com.example.exam.service;

import com.example.exam.dto.CategoryErrorRateDTO;
import com.example.exam.mapper.AnalysisMapper;
import com.example.exam.mapper.ExamAnswerMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AnalysisService {

        private final AnalysisMapper analysisMapper;
    private final ExamAnswerMapper examAnswerMapper;

        public AnalysisService(AnalysisMapper analysisMapper, ExamAnswerMapper examAnswerMapper) {
                this.analysisMapper = analysisMapper;
        this.examAnswerMapper = examAnswerMapper;
    }

    public Map<String, Double> calculateCategoryPerformance(Long userId) {
        // TODO: 实现更复杂的加权平均分计算逻辑
                return analysisMapper.getAverageScoreByCategory(userId);
    }

        public List<CategoryErrorRateDTO> getCategoryErrorRates(Long userId) {
        return examAnswerMapper.calculateCategoryErrorRates(userId);
    }
}
