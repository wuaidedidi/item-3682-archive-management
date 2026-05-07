package com.archive.mapper;

import com.archive.entity.BorrowRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    IPage<BorrowRecord> selectBorrowPage(Page<BorrowRecord> page,
                                          @Param("archiveTitle") String archiveTitle,
                                          @Param("borrowerId") Long borrowerId,
                                          @Param("status") Integer status);

    @Select("SELECT COUNT(*) FROM borrow_record WHERE status = 0")
    long countPending();

    @Select("SELECT COUNT(*) FROM borrow_record WHERE status = 1")
    long countBorrowing();
}
