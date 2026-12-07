package com.moneyflow.global.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Spring Security 단계(컨트롤러 이전)에서 발생하는 인증/인가 실패를
 * 공통 응답 포맷 { success, data, message, errorCode } JSON으로 내려준다.
 * - 401: 토큰 없음 / 만료 / 위조
 * - 403: 인증은 되었으나 권한 없음
 */
@Component
public class RestSecurityHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {

    /** JwtAuthenticationFilter가 토큰 검증 실패 원인을 담아두는 request attribute 이름 */
    public static final String JWT_ERROR_ATTR = "jwtError";

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        String code = request.getAttribute(JWT_ERROR_ATTR) instanceof String s ? s : "UNAUTHORIZED";
        String message = switch (code) {
            case "TOKEN_EXPIRED" -> "토큰이 만료되었습니다. 다시 로그인해 주세요.";
            case "INVALID_TOKEN" -> "유효하지 않은 토큰입니다. 다시 로그인해 주세요.";
            default -> "로그인이 필요합니다.";
        };
        write(response, HttpStatus.UNAUTHORIZED, code, message);
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        write(response, HttpStatus.FORBIDDEN, "FORBIDDEN", "접근 권한이 없습니다.");
    }

    // 메시지는 모두 따옴표/역슬래시가 없는 고정 문구이므로 문자열 조립으로 충분하다.
    private void write(HttpServletResponse response, HttpStatus status, String code, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(
                "{\"success\":false,\"data\":null,\"message\":\"" + message + "\",\"errorCode\":\"" + code + "\"}");
    }
}
