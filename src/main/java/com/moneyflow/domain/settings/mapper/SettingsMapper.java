package com.moneyflow.domain.settings.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SettingsMapper {
    void upsertBudget(@Param("userId") Long userId, @Param("yearMonth") String yearMonth, @Param("targetAmount") Long targetAmount);

    List<Map<String, Object>> findCategories(@Param("userId") Long userId);

    void insertCategory(@Param("userId") Long userId, @Param("name") String name, @Param("type") String type, @Param("colorCode") String colorCode);

    int deleteCategory(@Param("id") Long id, @Param("userId") Long userId);

    List<Map<String, Object>> findPaymentMethods(@Param("userId") Long userId);

    void insertPaymentMethod(@Param("userId") Long userId, @Param("name") String name, @Param("type") String type);

    int togglePaymentMethod(@Param("id") Long id, @Param("userId") Long userId);
}
