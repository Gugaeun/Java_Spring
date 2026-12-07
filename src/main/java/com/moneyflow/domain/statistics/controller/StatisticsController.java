package com.moneyflow.domain.statistics.controller;

import com.moneyflow.domain.statistics.mapper.StatisticsMapper;
import com.moneyflow.global.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsMapper statisticsMapper;

    private Long userId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> getSummary(@RequestParam int year, @RequestParam int month) {
        YearMonth ym = YearMonth.of(year, month);
        Map<String, Object> raw = statisticsMapper.findMonthlySummary(userId(), ym.toString(), ym.atDay(1), ym.atEndOfMonth());

        long income = ((Number) raw.get("totalIncome")).longValue();
        long expense = ((Number) raw.get("totalExpense")).longValue();
        long budget = ((Number) raw.get("targetBudget")).longValue();
        double usageRate = budget > 0 ? Math.round((expense * 1000.0 / budget)) / 10.0 : 0.0;

        Map<String, Object> result = new HashMap<>(raw);
        result.put("netIncome", income - expense);
        result.put("budgetUsageRate", usageRate);
        return ApiResponse.ok(result, "월간 요약 조회 성공");
    }

    @GetMapping("/calendar")
    public ApiResponse<List<Map<String, Object>>> getCalendar(@RequestParam int year, @RequestParam int month) {
        YearMonth ym = YearMonth.of(year, month);
        return ApiResponse.ok(statisticsMapper.findDailyCalendar(userId(), ym.atDay(1), ym.atEndOfMonth()), "캘린더 조회");
    }

    @GetMapping("/categories")
    public ApiResponse<List<Map<String, Object>>> getCategories(
            @RequestParam int year, @RequestParam int month, @RequestParam(defaultValue = "EXPENSE") String type) {
        YearMonth ym = YearMonth.of(year, month);
        return ApiResponse.ok(statisticsMapper.findCategoryBreakdown(userId(), type, ym.atDay(1), ym.atEndOfMonth()), "카테고리 비중 조회");
    }

    @GetMapping("/trends")
    public ApiResponse<List<Map<String, Object>>> getTrends(@RequestParam int year, @RequestParam int month) {
        YearMonth endYm = YearMonth.of(year, month);
        YearMonth startYm = endYm.minusMonths(5);
        return ApiResponse.ok(statisticsMapper.findSixMonthTrends(userId(), startYm.atDay(1), endYm.atEndOfMonth()), "6개월 추이 조회");
    }
}
