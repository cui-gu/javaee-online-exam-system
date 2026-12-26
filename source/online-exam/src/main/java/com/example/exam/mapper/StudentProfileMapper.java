package com.example.exam.mapper;

import com.example.exam.domain.StudentProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StudentProfileMapper {

    StudentProfile findByUserId(@Param("userId") Long userId);

    int insert(StudentProfile profile);

    int update(StudentProfile profile);
}
