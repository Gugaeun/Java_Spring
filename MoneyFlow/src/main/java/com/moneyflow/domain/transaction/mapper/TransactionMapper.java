package com.moneyflow.domain.transaction.mapper;

import com.moneyflow.domain.transaction.dto.TransactionDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface TransactionMapper {
    List<TransactionDto.Response> findTransactions(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("type") String type,
            @Param("categoryId") Long categoryId,
            @Param("paymentMethodId") Long paymentMethodId,
            @Param("keyword") String keyword
    );

    /** 해당 사용자 소유의 카테고리/결제수단이면 1, 아니면 0 */
    int countOwnedCategory(@Param("id") Long id, @Param("userId") Long userId);

    int countOwnedPaymentMethod(@Param("id") Long id, @Param("userId") Long userId);

    void insertTransaction(TransactionDto.SaveRequest request);

    int updateTransaction(TransactionDto.SaveRequest request);

    int deleteTransaction(@Param("id") Long id, @Param("userId") Long userId);
}
