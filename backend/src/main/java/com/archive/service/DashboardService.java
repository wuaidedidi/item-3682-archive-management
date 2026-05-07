package com.archive.service;

import com.archive.common.Result;
import com.archive.mapper.ArchiveMapper;
import com.archive.mapper.BorrowRecordMapper;
import com.archive.mapper.CategoryMapper;
import com.archive.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardService {

    private final ArchiveMapper archiveMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;

    public DashboardService(ArchiveMapper archiveMapper, BorrowRecordMapper borrowRecordMapper,
                            CategoryMapper categoryMapper, UserMapper userMapper) {
        this.archiveMapper = archiveMapper;
        this.borrowRecordMapper = borrowRecordMapper;
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
    }

    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalArchives", archiveMapper.countTotal());
        stats.put("activeArchives", archiveMapper.countActive());
        stats.put("todayArchives", archiveMapper.countToday());
        stats.put("totalCategories", categoryMapper.selectCount(null));
        stats.put("pendingBorrows", borrowRecordMapper.countPending());
        stats.put("borrowingCount", borrowRecordMapper.countBorrowing());
        stats.put("totalUsers", userMapper.selectCount(null));
        return Result.success(stats);
    }
}
