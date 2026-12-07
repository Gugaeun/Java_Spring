package com.moneyflow.domain.auth.mapper;

import com.moneyflow.domain.auth.dto.AuthDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuthMapper {
    AuthDto.UserRecord findByEmail(@Param("email") String email);

    void insertUser(AuthDto.SignupRequest request);

    void insertDefaultCategories(@Param("userId") Long userId);

    void insertDefaultPaymentMethod(@Param("userId") Long userId);
}
