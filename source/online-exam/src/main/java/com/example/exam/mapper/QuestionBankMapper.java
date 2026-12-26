package com.example.exam.mapper;

import com.example.exam.domain.QuestionBank;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QuestionBankMapper {

    List<QuestionBank> search(@Param("keyword") String keyword,
                              @Param("questionType") String questionType);

    List<QuestionBank> findAll();

    QuestionBank findById(@Param("id") Long id);

    int insert(QuestionBank questionBank);

    int update(QuestionBank questionBank);

    int deleteById(@Param("id") Long id);

    List<String> findDistinctCategories();

    List<QuestionBank> findRandomQuestions(@Param("category") String category,
                                         @Param("difficulty") String difficulty,
                                         @Param("count") int count);

    List<QuestionBank> findQuestionsByCategoryAndDifficulty(@Param("category") String category, @Param("difficulty") String difficulty);
}
