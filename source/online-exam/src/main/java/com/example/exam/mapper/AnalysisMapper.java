package com.example.exam.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

@Mapper
public interface AnalysisMapper {

    Map<String, Double> getAverageScoreByCategory(@Param("userId") Long userId);

}
