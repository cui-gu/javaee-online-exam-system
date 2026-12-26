package com.example.exam.mapper;

import com.example.exam.domain.ExamAnswer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import com.example.exam.dto.CategoryErrorRateDTO;

import java.util.List;

/**
 * ExamAnswer 表的 Mapper 接口，配合 MyBatis XML 完成数据库访问。
 */
@Mapper
public interface ExamAnswerMapper {

    int insertBatch(@Param("list") List<ExamAnswer> answers);

    int updateAiJudgeResult(@Param("answer") ExamAnswer answer);

    List<ExamAnswer> selectByAttemptId(@Param("attemptId") Long attemptId);

    java.math.BigDecimal sumScoresByAttemptId(@Param("attemptId") Long attemptId);

    List<ExamAnswer> selectPendingAiJudge(@Param("limit") int limit);

    void deleteByAttemptIds(@Param("attemptIds") List<Long> attemptIds);

    void updateScore(@Param("answerId") Long answerId, @Param("score") BigDecimal score);

        List<CategoryErrorRateDTO> calculateCategoryErrorRates(@Param("userId") Long userId);
}
