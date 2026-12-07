package com.moneyflow.domain.auth.controller;

import com.moneyflow.domain.auth.dto.AuthDto;
import com.moneyflow.domain.auth.mapper.AuthMapper;
import com.moneyflow.global.common.ApiResponse;
import com.moneyflow.global.security.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthMapper authMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/signup")
    @Transactional
    public ApiResponse<Long> signup(@Valid @RequestBody AuthDto.SignupRequest req) {
        if (authMapper.findByEmail(req.getEmail()) != null) {
            return ApiResponse.fail("이미 가입된 이메일입니다.", "DUPLICATE_EMAIL");
        }
        req.setPassword(passwordEncoder.encode(req.getPassword()));
        authMapper.insertUser(req);
        authMapper.insertDefaultCategories(req.getId());
        authMapper.insertDefaultPaymentMethod(req.getId());
        return ApiResponse.ok(req.getId(), "회원가입 및 기본 데이터 생성 완료");
    }

    @PostMapping("/login")
    public ApiResponse<AuthDto.TokenResponse> login(@Valid @RequestBody AuthDto.LoginRequest req) {
        AuthDto.UserRecord user = authMapper.findByEmail(req.getEmail());
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            return ApiResponse.fail("이메일 또는 비밀번호가 일치하지 않습니다.", "INVALID_CREDENTIALS");
        }
        String token = jwtTokenProvider.createAccessToken(user.getId(), user.getEmail());
        return ApiResponse.ok(new AuthDto.TokenResponse(token, user.getNickname()), "로그인 성공");
    }
}
