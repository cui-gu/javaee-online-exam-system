package com.example.exam.mapper;

import com.example.exam.domain.ExamInvigilateLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ExamInvigilateLogMapper {

    void insert(ExamInvigilateLog log);

    List<ExamInvigilateLog> findByAttemptId(@Param("attemptId") Long attemptId);

    void deleteByAttemptIds(@Param("attemptIds") List<Long> attemptIds);
}
