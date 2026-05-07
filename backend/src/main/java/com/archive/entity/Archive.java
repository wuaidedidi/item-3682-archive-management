package com.archive.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("archive")
public class Archive {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String archiveNo;
    private String title;
    private Long categoryId;
    private String description;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private String securityLevel;
    private Integer status;
    private Long creatorId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String categoryName;
    @TableField(exist = false)
    private String creatorName;
}
