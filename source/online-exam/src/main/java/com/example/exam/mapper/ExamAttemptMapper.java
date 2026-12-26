package com.example.exam.mapper;

import com.example.exam.domain.ExamAttempt;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface ExamAttemptMapper {

    void insertAttempt(ExamAttempt attempt);

    int markSubmitted(@Param("id") Long id,
                      @Param("status") ExamAttempt.Status status,
                      @Param("submitTime") java.time.LocalDateTime submitTime);

    List<ExamAttempt> selectPendingScoreSync(@Param("limit") int limit);

    ExamAttempt findById(@Param("id") Long id);

    ExamAttempt findByPaperAndUser(@Param("paperId") Long paperId,
                                   @Param("userId") Long userId);

    int updateManualAdjust(ExamAttempt attempt);

    void updateScores(ExamAttempt attempt);

    List<ExamAttempt> listByUserId(@Param("userId") Long userId);

    List<ExamAttempt> findAll();

    List<ExamAttempt> findByPaperId(@Param("paperId") Long paperId);

    void deleteByPaperId(@Param("paperId") Long paperId);

    void updateTotalScore(@Param("attemptId") Long attemptId, @Param("totalScore") BigDecimal totalScore);

    int countByUserIdAndPaperId(@Param("userId") Long userId, @Param("paperId") Long paperId);
}
