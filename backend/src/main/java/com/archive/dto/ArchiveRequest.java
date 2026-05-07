package com.archive.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ArchiveRequest {
    @NotBlank(message = "档案标题不能为空")
    private String title;

    @NotNull(message = "档案分类不能为空")
    private Long categoryId;

    private String description;
    private String securityLevel;
}
