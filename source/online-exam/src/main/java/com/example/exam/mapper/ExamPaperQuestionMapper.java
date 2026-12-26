package com.example.exam.mapper;

import com.example.exam.domain.ExamPaperQuestion;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ExamPaperQuestionMapper {

    int insertBatch(List<ExamPaperQuestion> paperQuestions);

    int deleteByPaperId(Long paperId);

}
