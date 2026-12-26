package com.example.exam.service;

import com.example.exam.domain.ExamPaper;
import com.example.exam.domain.ExamPaperQuestion;
import com.example.exam.domain.QuestionBank;
import com.example.exam.mapper.ExamPaperMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ExamPaperService {

    private final ExamPaperMapper examPaperMapper;
    private final QuestionService questionService;

    public ExamPaperService(ExamPaperMapper examPaperMapper, QuestionService questionService) {
        this.examPaperMapper = examPaperMapper;
        this.questionService = questionService;
    }

    public List<ExamPaper> listAll() {
        List<ExamPaper> papers = examPaperMapper.findAll();
        papers.forEach(this::hydrateQuestions);
        return papers;
    }

    public ExamPaper getPaper(Long id) {
        ExamPaper paper = examPaperMapper.findById(id);
        hydrateQuestions(paper);
        return paper;
    }

    @Transactional
    public Long savePaper(ExamPaper paper, List<QuestionBank> selectedQuestions) {
        if (paper.getCreatorId() == null) {
            paper.setCreatorId(1L);
        }
        if (paper.getPublishStatus() == null) {
            paper.setPublishStatus(ExamPaper.PublishStatus.DRAFT);
        }
        if (paper.getStartTime() == null) {
            paper.setStartTime(LocalDateTime.now());
        }
        if (paper.getEndTime() == null) {
            paper.setEndTime(paper.getStartTime().plusHours(1));
        }
        if (paper.getId() == null) {
            examPaperMapper.insert(paper);
        } else {
            examPaperMapper.update(paper);
            examPaperMapper.deletePaperQuestions(paper.getId());
        }
        List<ExamPaperQuestion> paperQuestions = new ArrayList<>();
        int order = 1;
        for (QuestionBank question : selectedQuestions) {
            ExamPaperQuestion pq = new ExamPaperQuestion();
            pq.setPaperId(paper.getId());
            pq.setQuestionId(question.getId());
            pq.setScore(question.getScore() == null ? BigDecimal.ONE : question.getScore());
            pq.setOrderNo(order++);
            paperQuestions.add(pq);
        }
        if (!paperQuestions.isEmpty()) {
            examPaperMapper.insertPaperQuestions(paper.getId(), paperQuestions);
        }
        return paper.getId();
    }

    public List<QuestionBank> markSelectedQuestions(ExamPaper paper, Map<Long, BigDecimal> scoreMap) {
        List<QuestionBank> questions = questionService.findAll();
        if (paper != null && paper.getQuestions() != null) {
            for (QuestionBank q : questions) {
                paper.getQuestions().stream()
                        .filter(pq -> pq.getQuestionId().equals(q.getId()))
                        .findFirst()
                        .ifPresent(pq -> {
                            q.setSelected(true);
                            q.setScore(scoreMap.getOrDefault(q.getId(), pq.getScore()));
                        });
            }
        }
        return questions;
    }

    private void hydrateQuestions(ExamPaper paper) {
        if (paper == null || paper.getQuestions() == null) {
            return;
        }
        paper.getQuestions().forEach(pq -> {
            QuestionBank question = pq.getQuestion();
            questionService.hydrateOptions(question);
        });
    }
}
