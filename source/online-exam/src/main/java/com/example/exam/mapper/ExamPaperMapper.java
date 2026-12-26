package com.example.exam.mapper;

import com.example.exam.domain.ExamPaper;
import com.example.exam.domain.ExamPaperQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ExamPaperMapper {

    List<ExamPaper> findAll();

    ExamPaper findById(@Param("id") Long id);


    int insert(ExamPaper paper);

    int update(ExamPaper paper);

    int deletePaperQuestions(@Param("paperId") Long paperId);

    int insertPaperQuestions(@Param("paperId") Long paperId,
                             @Param("items") List<ExamPaperQuestion> questions);

    int deleteById(Long paperId);
}
