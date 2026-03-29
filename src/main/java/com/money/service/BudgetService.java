package com.money.service;

import com.money.dto.BudgetRequest;
import com.money.entity.Budget;
import com.money.mapper.BudgetMapper;
import com.money.mapper.RecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Service
public class BudgetService {

    @Autowired
    private BudgetMapper budgetMapper;

    @Autowired
    private RecordMapper recordMapper;

    private static final Long DEFAULT_USER_ID = 1L;

    public Map<String, Object> getBudgetInfo(String month) {
        if (month == null || month.isEmpty()) {
            month = getCurrentMonth();
        }

        Budget budget = budgetMapper.selectByUserIdAndMonth(DEFAULT_USER_ID, month);

        BigDecimal budgetAmount = budget != null ? budget.getAmount() : BigDecimal.ZERO;
        
        YearMonth yearMonth = YearMonth.parse(month);
        BigDecimal spent = recordMapper.sumByUserIdAndTypeAndYearMonth(
                DEFAULT_USER_ID, "expense", yearMonth.getYear(), yearMonth.getMonthValue());
        if (spent == null) {
            spent = BigDecimal.ZERO;
        }
        BigDecimal remaining = budgetAmount.subtract(spent);

        Map<String, Object> result = new HashMap<>();
        result.put("budget", budgetAmount);
        result.put("spent", spent);
        result.put("remaining", remaining);

        return result;
    }

    public Map<String, Object> getDailyAvailable(String month) {
        if (month == null || month.isEmpty()) {
            month = getCurrentMonth();
        }

        Budget budget = budgetMapper.selectByUserIdAndMonth(DEFAULT_USER_ID, month);

        BigDecimal budgetAmount = budget != null ? budget.getAmount() : BigDecimal.ZERO;
        
        YearMonth yearMonth = YearMonth.parse(month);
        BigDecimal spent = recordMapper.sumByUserIdAndTypeAndYearMonth(
                DEFAULT_USER_ID, "expense", yearMonth.getYear(), yearMonth.getMonthValue());
        if (spent == null) {
            spent = BigDecimal.ZERO;
        }
        BigDecimal remaining = budgetAmount.subtract(spent);

        LocalDate lastDayOfMonth = yearMonth.atEndOfMonth();
        LocalDate today = LocalDate.now();
        
        long daysRemaining = ChronoUnit.DAYS.between(today, lastDayOfMonth) + 1;
        if (daysRemaining < 0) {
            daysRemaining = 0;
        }

        BigDecimal dailyAvailable = BigDecimal.ZERO;
        if (daysRemaining > 0 && remaining.compareTo(BigDecimal.ZERO) > 0) {
            dailyAvailable = remaining.divide(BigDecimal.valueOf(daysRemaining), 2, RoundingMode.HALF_UP);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("dailyAvailable", dailyAvailable);
        result.put("daysRemaining", daysRemaining);

        return result;
    }

    @Transactional
    public Budget setBudget(BudgetRequest request) {
        String month = request.getMonth();
        if (month == null || month.isEmpty()) {
            month = getCurrentMonth();
        }

        Budget budget;
        Budget existingBudget = budgetMapper.selectByUserIdAndMonth(DEFAULT_USER_ID, month);
        if (existingBudget != null) {
            budget = existingBudget;
            budget.setAmount(request.getAmount());
            budget.setUpdatedAt(LocalDateTime.now());
            budgetMapper.updateById(budget);
        } else {
            budget = new Budget();
            budget.setUserId(DEFAULT_USER_ID);
            budget.setMonth(month);
            budget.setAmount(request.getAmount());
            LocalDateTime now = LocalDateTime.now();
            budget.setCreatedAt(now);
            budget.setUpdatedAt(now);
            budgetMapper.insert(budget);
        }
        return budget;
    }

    private String getCurrentMonth() {
        LocalDate now = LocalDate.now();
        return String.format("%04d-%02d", now.getYear(), now.getMonthValue());
    }
}
