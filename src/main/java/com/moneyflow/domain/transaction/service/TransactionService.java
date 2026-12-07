package com.moneyflow.domain.transaction.service;

import com.moneyflow.domain.transaction.dto.TransactionDto;
import com.moneyflow.domain.transaction.mapper.TransactionMapper;
import com.moneyflow.global.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionMapper transactionMapper;

    public List<TransactionDto.Response> getMonthlyTransactions(
            Long userId, int year, int month, String type, Long categoryId, Long paymentMethodId, String keyword) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();
        return transactionMapper.findTransactions(userId, startDate, endDate, type, categoryId, paymentMethodId, keyword);
    }

    /** 다른 사용자의 카테고리/결제수단 id를 참조하지 못하도록 소유권을 확인한다. (FK는 존재 여부만 검사) */
    private void validateReferences(Long userId, TransactionDto.SaveRequest request) {
        Long categoryId = request.getCategoryId();
        if (categoryId != null && transactionMapper.countOwnedCategory(categoryId, userId) == 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_CATEGORY", "존재하지 않거나 사용할 수 없는 카테고리입니다.");
        }
        Long paymentMethodId = request.getPaymentMethodId();
        if (paymentMethodId != null && transactionMapper.countOwnedPaymentMethod(paymentMethodId, userId) == 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PAYMENT_METHOD", "존재하지 않거나 사용할 수 없는 결제수단입니다.");
        }
    }

    @Transactional
    public Long create(Long userId, TransactionDto.SaveRequest request) {
        validateReferences(userId, request);
        request.setUserId(userId);
        transactionMapper.insertTransaction(request);
        return request.getId();
    }

    @Transactional
    public void update(Long userId, Long id, TransactionDto.SaveRequest request) {
        validateReferences(userId, request);
        request.setId(id);
        request.setUserId(userId);
        int updated = transactionMapper.updateTransaction(request);
        if (updated == 0) {
            throw ApiException.notFound("TRANSACTION_NOT_FOUND", "수정 권한이 없거나 존재하지 않는 거래 내역입니다.");
        }
    }

    @Transactional
    public void delete(Long userId, Long id) {
        int deleted = transactionMapper.deleteTransaction(id, userId);
        if (deleted == 0) {
            throw ApiException.notFound("TRANSACTION_NOT_FOUND", "삭제 권한이 없거나 존재하지 않는 거래 내역입니다.");
        }
    }
}
