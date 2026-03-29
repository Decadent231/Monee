package com.money.controller;

import com.money.common.Result;
import com.money.dto.RecordRequest;
import com.money.entity.Record;
import com.money.service.RecordService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/records")
@CrossOrigin(origins = "*")
public class RecordController {

    @Autowired
    private RecordService recordService;

    @GetMapping
    public Result<Map<String, Object>> getRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        
        IPage<Record> recordPage = recordService.getRecords(page, size, startDate, endDate, type, categoryId, keyword);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", recordPage.getRecords());
        result.put("total", recordPage.getTotal());
        
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Record> getRecordById(@PathVariable Long id) {
        return recordService.getRecordById(id)
                .map(Result::success)
                .orElse(Result.error(404, "记录不存在"));
    }

    @PostMapping
    public Result<Record> createRecord(@Valid @RequestBody RecordRequest request) {
        Record record = recordService.createRecord(request);
        return Result.success(record);
    }

    @PutMapping("/{id}")
    public Result<Record> updateRecord(@PathVariable Long id, @Valid @RequestBody RecordRequest request) {
        return recordService.updateRecord(id, request)
                .map(Result::success)
                .orElse(Result.error(404, "记录不存在"));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        if (recordService.deleteRecord(id)) {
            return Result.success();
        }
        return Result.error(404, "记录不存在");
    }
}
