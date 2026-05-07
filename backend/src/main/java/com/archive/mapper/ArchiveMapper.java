package com.archive.mapper;

import com.archive.entity.Archive;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ArchiveMapper extends BaseMapper<Archive> {

    IPage<Archive> selectArchivePage(Page<Archive> page,
                                     @Param("title") String title,
                                     @Param("categoryId") Long categoryId,
                                     @Param("securityLevel") String securityLevel,
                                     @Param("status") Integer status);

    @Select("SELECT COUNT(*) FROM archive WHERE deleted = 0")
    long countTotal();

    @Select("SELECT COUNT(*) FROM archive WHERE deleted = 0 AND status = 1")
    long countActive();

    @Select("SELECT COUNT(*) FROM archive WHERE deleted = 0 AND DATE(create_time) = CURDATE()")
    long countToday();
}
