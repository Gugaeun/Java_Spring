package com.moneyflow.domain.transaction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

public class TransactionDto {

    @Data
    public static class SaveRequest {
        private Long id;
        private Long userId;

        @NotBlank(message = "거래 유형(INCOME/EXPENSE)은 필수입니다.")
        @Pattern(regexp = "INCOME|EXPENSE", message = "거래 유형은 INCOME 또는 EXPENSE여야 합니다.")
        private String type;

        @NotNull(message = "금액은 필수입니다.")
        @Positive(message = "금액은 0보다 커야 합니다.")
        private Long amount;

        @NotNull(message = "거래 일자는 필수입니다.")
        private LocalDate transactionDate;

        private Long categoryId;
        private Long paymentMethodId;

        @Size(max = 255, message = "메모는 255자 이하로 입력하세요.")
        private String memo;
    }

    @Data
    public static class Response {
        private Long id;
        private String type;
        private Long amount;
        private LocalDate transactionDate;
        private Long categoryId;
        private String categoryName;
        private String categoryColor;
        private Long paymentMethodId;
        private String paymentMethodName;
        private String memo;
    }
}
