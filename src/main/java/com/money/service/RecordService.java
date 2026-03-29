package com.money.service;

import com.money.dto.RecordRequest;
import com.money.entity.Category;
import com.money.entity.Record;
import com.money.mapper.CategoryMapper;
import com.money.mapper.RecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RecordService {

    @Autowired
    private RecordMapper recordMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    private static final Long DEFAULT_USER_ID = 1L;

    public IPage<Record> getRecords(int page, int size, LocalDate startDate, LocalDate endDate,
                                    String type, Long categoryId, String keyword) {
        Page<Record> pageable = new Page<>(page, size);
        IPage<Record> records = recordMapper.selectByFilters(pageable, DEFAULT_USER_ID, startDate, endDate,
                type, categoryId, keyword);
        
        Map<Long, String> categoryMap = getCategoryMap();
        records.getRecords().forEach(record -> {
            record.setCategoryName(categoryMap.get(record.getCategoryId()));
        });
        
        return records;
    }

    public Optional<Record> getRecordById(Long id) {
        Optional<Record> record = Optional.ofNullable(recordMapper.selectById(id));
        record.ifPresent(r -> {
            Category category = categoryMapper.selectById(r.getCategoryId());
            if (category != null) {
                r.setCategoryName(category.getName());
            }
        });
        return record;
    }

    @Transactional
    public Record createRecord(RecordRequest request) {
        Record record = new Record();
        record.setUserId(DEFAULT_USER_ID);
        record.setDate(request.getDate());
        record.setType(request.getType());
        record.setCategoryId(request.getCategoryId());
        record.setAmount(request.getAmount());
        record.setRemark(request.getRemark());
        LocalDateTime now = LocalDateTime.now();
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        
        recordMapper.insert(record);
        Category category = categoryMapper.selectById(request.getCategoryId());
        if (category != null) {
            record.setCategoryName(category.getName());
        }
        
        return record;
    }

    @Transactional
    public Optional<Record> updateRecord(Long id, RecordRequest request) {
        Record record = recordMapper.selectById(id);
        if (record == null) {
            return Optional.empty();
        }

        record.setDate(request.getDate());
        record.setType(request.getType());
        record.setCategoryId(request.getCategoryId());
        record.setAmount(request.getAmount());
        record.setRemark(request.getRemark());
        record.setUpdatedAt(LocalDateTime.now());

        recordMapper.updateById(record);
        Category category = categoryMapper.selectById(request.getCategoryId());
        if (category != null) {
            record.setCategoryName(category.getName());
        }

        return Optional.of(record);
    }

    @Transactional
    public boolean deleteRecord(Long id) {
        return recordMapper.deleteById(id) > 0;
    }

    public List<Record> getRecentRecords() {
        List<Record> records = recordMapper.selectByUserIdOrderByDateDesc(DEFAULT_USER_ID);
        Map<Long, String> categoryMap = getCategoryMap();
        records.forEach(record -> {
            record.setCategoryName(categoryMap.get(record.getCategoryId()));
        });
        return records.size() > 5 ? records.subList(0, 5) : records;
    }

    private Map<Long, String> getCategoryMap() {
        Map<Long, String> map = new HashMap<>();
        categoryMapper.selectList(null).forEach(c -> map.put(c.getId(), c.getName()));
        return map;
    }
}
