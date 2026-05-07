package com.archive.service;

import com.archive.common.PageResult;
import com.archive.common.Result;
import com.archive.dto.BorrowRequest;
import com.archive.entity.Archive;
import com.archive.entity.BorrowRecord;
import com.archive.mapper.ArchiveMapper;
import com.archive.mapper.BorrowRecordMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class BorrowService {

    private static final Logger logger = LoggerFactory.getLogger(BorrowService.class);

    private final BorrowRecordMapper borrowRecordMapper;
    private final ArchiveMapper archiveMapper;

    public BorrowService(BorrowRecordMapper borrowRecordMapper, ArchiveMapper archiveMapper) {
        this.borrowRecordMapper = borrowRecordMapper;
        this.archiveMapper = archiveMapper;
    }

    public Result<PageResult<BorrowRecord>> list(int page, int size, String archiveTitle,
                                                  Long borrowerId, Integer status) {
        Page<BorrowRecord> pageParam = new Page<>(page, size);
        var result = borrowRecordMapper.selectBorrowPage(pageParam, archiveTitle, borrowerId, status);
        PageResult<BorrowRecord> pageResult = new PageResult<>(
                result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize()
        );
        return Result.success(pageResult);
    }

    @Transactional
    public Result<Void> borrow(BorrowRequest request, Long borrowerId) {
        Archive archive = archiveMapper.selectById(request.getArchiveId());
        if (archive == null) {
            return Result.error("档案不存在");
        }
        if (archive.getStatus() != 1) {
            return Result.error("该档案当前不可借阅");
        }

        BorrowRecord record = new BorrowRecord();
        record.setArchiveId(request.getArchiveId());
        record.setBorrowerId(borrowerId);
        record.setBorrowDate(LocalDate.now());
        record.setExpectedReturnDate(request.getExpectedReturnDate());
        record.setPurpose(request.getPurpose());
        record.setStatus(0);

        borrowRecordMapper.insert(record);
        logger.info("用户 {} 申请借阅档案 {}", borrowerId, archive.getTitle());
        return Result.success("借阅申请已提交", null);
    }

    @Transactional
    public Result<Void> approve(Long id, Long approverId, boolean approved, String remark) {
        BorrowRecord record = borrowRecordMapper.selectById(id);
        if (record == null) {
            return Result.error("借阅记录不存在");
        }
        if (record.getStatus() != 0) {
            return Result.error("该记录已处理");
        }

        record.setApproverId(approverId);
        record.setRemark(remark);

        if (approved) {
            record.setStatus(1);
            Archive archive = archiveMapper.selectById(record.getArchiveId());
            if (archive != null) {
                archive.setStatus(2);
                archiveMapper.updateById(archive);
            }
            logger.info("审批通过: 借阅记录 {}", id);
        } else {
            record.setStatus(3);
            logger.info("审批拒绝: 借阅记录 {}", id);
        }

        borrowRecordMapper.updateById(record);
        return Result.success(approved ? "已批准借阅" : "已拒绝借阅", null);
    }

    @Transactional
    public Result<Void> returnArchive(Long id) {
        BorrowRecord record = borrowRecordMapper.selectById(id);
        if (record == null) {
            return Result.error("借阅记录不存在");
        }
        if (record.getStatus() != 1) {
            return Result.error("该记录状态不正确");
        }

        record.setStatus(2);
        record.setActualReturnDate(LocalDate.now());
        borrowRecordMapper.updateById(record);

        Archive archive = archiveMapper.selectById(record.getArchiveId());
        if (archive != null) {
            archive.setStatus(1);
            archiveMapper.updateById(archive);
        }

        logger.info("档案归还成功: 借阅记录 {}", id);
        return Result.success("归还成功", null);
    }
}
