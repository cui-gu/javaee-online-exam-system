package com.example.exam.mapper;

import com.example.exam.domain.UserAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserAccountMapper {

    UserAccount findByUsername(@Param("username") String username);

    UserAccount findById(@Param("id") Long id);

    int insert(UserAccount userAccount);
}
