package com.archive.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class BorrowRequest {
    @NotNull(message = "档案ID不能为空")
    private Long archiveId;

    @NotNull(message = "预计归还日期不能为空")
    private LocalDate expectedReturnDate;

    private String purpose;
}
