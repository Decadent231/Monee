package com.money.controller;

import com.money.common.Result;
import com.money.service.StatisticsQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*")
public class StatisticsController {

    @Autowired
    private StatisticsQueryService statisticsService;

    @GetMapping("/monthly")
    public Result<Map<String, Object>> getMonthlyStatistics(@RequestParam(required = false) String month) {
        return Result.success(statisticsService.getMonthlyStatistics(month));
    }

    @GetMapping("/category")
    public Result<List<Map<String, Object>>> getCategoryStatistics(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String type) {
        return Result.success(statisticsService.getCategoryStatistics(month, type));
    }

    @GetMapping("/trend")
    public Result<Map<String, Object>> getTrendStatistics(@RequestParam(required = false) String month) {
        return Result.success(statisticsService.getTrendStatistics(month));
    }

    @GetMapping("/yearly")
    public Result<Map<String, Object>> getYearlyStatistics(@RequestParam(required = false) Integer year) {
        return Result.success(statisticsService.getYearlyStatistics(year));
    }

    @GetMapping("/category/yearly")
    public Result<List<Map<String, Object>>> getYearlyCategoryStatistics(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String type) {
        return Result.success(statisticsService.getYearlyCategoryStatistics(year, type));
    }

    @GetMapping("/trend/yearly")
    public Result<Map<String, Object>> getYearlyTrendStatistics(@RequestParam(required = false) Integer year) {
        return Result.success(statisticsService.getYearlyTrendStatistics(year));
    }
}
