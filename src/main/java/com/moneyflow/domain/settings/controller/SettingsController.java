package com.moneyflow.domain.settings.controller;

import com.moneyflow.domain.settings.mapper.SettingsMapper;
import com.moneyflow.global.common.ApiResponse;
import com.moneyflow.global.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SettingsController {

    private static final Set<String> CATEGORY_TYPES = Set.of("INCOME", "EXPENSE");
    private static final Set<String> PAYMENT_TYPES = Set.of("CASH", "CHECK_CARD", "CREDIT_CARD", "ACCOUNT");

    private final SettingsMapper settingsMapper;

    private Long userId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /** 본문 값이 없거나 공백이면 400, maxLen을 넘으면 400 */
    private static String requireText(Map<String, ?> body, String key, String label, int maxLen) {
        Object v = body == null ? null : body.get(key);
        String s = v == null ? "" : v.toString().trim();
        if (s.isEmpty()) {
            throw ApiException.badRequest(label + "은(는) 필수입니다.");
        }
        if (s.length() > maxLen) {
            throw ApiException.badRequest(label + "은(는) " + maxLen + "자 이하로 입력하세요.");
        }
        return s;
    }

    private static String requireOneOf(Map<String, ?> body, String key, String label, Set<String> allowed) {
        String s = requireText(body, key, label, 20);
        if (!allowed.contains(s)) {
            throw ApiException.badRequest(label + "은(는) " + allowed.stream().sorted().toList() + " 중 하나여야 합니다.");
        }
        return s;
    }

    @PutMapping("/budgets")
    public ApiResponse<Void> saveBudget(@RequestBody Map<String, Object> body) {
        String yearMonth = requireText(body, "yearMonth", "연월(yearMonth)", 7);
        if (!yearMonth.matches("\\d{4}-(0[1-9]|1[0-2])")) {
            throw ApiException.badRequest("연월(yearMonth)은 YYYY-MM 형식이어야 합니다.");
        }
        long targetAmount;
        try {
            targetAmount = Long.parseLong(requireText(body, "targetAmount", "목표 예산(targetAmount)", 18));
        } catch (NumberFormatException e) {
            throw ApiException.badRequest("목표 예산(targetAmount)은 숫자여야 합니다.");
        }
        if (targetAmount <= 0) {
            throw ApiException.badRequest("목표 예산(targetAmount)은 0보다 커야 합니다.");
        }
        settingsMapper.upsertBudget(userId(), yearMonth, targetAmount);
        return ApiResponse.ok(null, "월 예산이 저장되었습니다.");
    }

    @GetMapping("/categories")
    public ApiResponse<List<Map<String, Object>>> getCategories() {
        return ApiResponse.ok(settingsMapper.findCategories(userId()), "카테고리 조회");
    }

    @PostMapping("/categories")
    public ApiResponse<Void> addCategory(@RequestBody Map<String, String> body) {
        String name = requireText(body, "name", "카테고리 이름", 50);
        String type = requireOneOf(body, "type", "카테고리 유형(type)", CATEGORY_TYPES);
        String colorCode = body.getOrDefault("colorCode", "#EF4444");
        if (colorCode == null || colorCode.length() > 20) {
            throw ApiException.badRequest("색상 코드는 20자 이하로 입력하세요.");
        }
        settingsMapper.insertCategory(userId(), name, type, colorCode);
        return ApiResponse.ok(null, "카테고리 등록 완료");
    }

    @DeleteMapping("/categories/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        if (settingsMapper.deleteCategory(id, userId()) == 0) {
            throw ApiException.notFound("CATEGORY_NOT_FOUND", "존재하지 않거나 삭제 권한이 없는 카테고리입니다.");
        }
        return ApiResponse.ok(null, "카테고리 삭제 완료 (기존 거래는 미분류로 유지)");
    }

    @GetMapping("/payment-methods")
    public ApiResponse<List<Map<String, Object>>> getPaymentMethods() {
        return ApiResponse.ok(settingsMapper.findPaymentMethods(userId()), "결제수단 조회");
    }

    @PostMapping("/payment-methods")
    public ApiResponse<Void> addPaymentMethod(@RequestBody Map<String, String> body) {
        String name = requireText(body, "name", "결제수단 이름", 50);
        String type = requireOneOf(body, "type", "결제수단 유형(type)", PAYMENT_TYPES);
        settingsMapper.insertPaymentMethod(userId(), name, type);
        return ApiResponse.ok(null, "결제수단 등록 완료");
    }

    @PatchMapping("/payment-methods/{id}/toggle")
    public ApiResponse<Void> togglePaymentMethod(@PathVariable Long id) {
        if (settingsMapper.togglePaymentMethod(id, userId()) == 0) {
            throw ApiException.notFound("PAYMENT_METHOD_NOT_FOUND", "존재하지 않거나 변경 권한이 없는 결제수단입니다.");
        }
        return ApiResponse.ok(null, "결제수단 상태 변경");
    }
}
