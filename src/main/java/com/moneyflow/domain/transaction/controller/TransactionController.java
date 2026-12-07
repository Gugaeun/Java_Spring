package com.moneyflow.domain.transaction.controller;

import com.moneyflow.domain.transaction.dto.TransactionDto;
import com.moneyflow.domain.transaction.service.TransactionService;
import com.moneyflow.global.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // JWT 필터가 SecurityContext에 심어둔 userId(Long)를 추출. 인증 정보가 없으면 테스트 계정 1L.
    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Long userId) {
            return userId;
        }
        return 1L;
    }

    @GetMapping
    public ApiResponse<List<TransactionDto.Response>> getList(
            @RequestParam(defaultValue = "2026") int year,
            @RequestParam(defaultValue = "12") int month,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long paymentMethodId,
            @RequestParam(required = false) String keyword
    ) {
        List<TransactionDto.Response> list = transactionService.getMonthlyTransactions(
                getCurrentUserId(), year, month, type, categoryId, paymentMethodId, keyword);
        return ApiResponse.ok(list, "거래 내역 조회 성공");
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Long>> create(@Valid @RequestBody TransactionDto.SaveRequest request) {
        Long id = transactionService.create(getCurrentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(id, "저장되었습니다."));
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody TransactionDto.SaveRequest request) {
        transactionService.update(getCurrentUserId(), id, request);
        return ApiResponse.ok(null, "수정되었습니다.");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        transactionService.delete(getCurrentUserId(), id);
        return ApiResponse.ok(null, "삭제되었습니다.");
    }
}
