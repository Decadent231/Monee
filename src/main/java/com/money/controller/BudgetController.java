package com.money.controller;

import com.money.common.Result;
import com.money.dto.BudgetRequest;
import com.money.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/budget")
@CrossOrigin(origins = "*")
public class BudgetController {

    @Autowired
    private BudgetService budgetService;

    @GetMapping
    public Result<Map<String, Object>> getBudget(@RequestParam(required = false) String month) {
        return Result.success(budgetService.getBudgetInfo(month));
    }

    @PostMapping
    public Result<Map<String, Object>> setBudget(@Valid @RequestBody BudgetRequest request) {
        budgetService.setBudget(request);
        Map<String, Object> result = new HashMap<>();
        result.put("budget", request.getAmount());
        result.put("month", request.getMonth());
        return Result.success(result);
    }

    @GetMapping("/daily-available")
    public Result<Map<String, Object>> getDailyAvailable(@RequestParam(required = false) String month) {
        return Result.success(budgetService.getDailyAvailable(month));
    }
}
