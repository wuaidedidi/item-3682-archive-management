package com.archive.controller;

import com.archive.common.PageResult;
import com.archive.common.Result;
import com.archive.dto.BorrowRequest;
import com.archive.entity.BorrowRecord;
import com.archive.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @GetMapping
    public Result<PageResult<BorrowRecord>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String archiveTitle,
            @RequestParam(required = false) Long borrowerId,
            @RequestParam(required = false) Integer status) {
        return borrowService.list(page, size, archiveTitle, borrowerId, status);
    }

    @GetMapping("/my")
    public Result<PageResult<BorrowRecord>> myBorrows(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String archiveTitle,
            @RequestParam(required = false) Integer status,
            Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return borrowService.list(page, size, archiveTitle, userId, status);
    }

    @PostMapping
    public Result<Void> borrow(@Valid @RequestBody BorrowRequest request, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return borrowService.borrow(request, userId);
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> approve(@PathVariable Long id, @RequestBody Map<String, Object> body,
                                Authentication auth) {
        Long approverId = (Long) auth.getPrincipal();
        boolean approved = (Boolean) body.get("approved");
        String remark = (String) body.getOrDefault("remark", "");
        return borrowService.approve(id, approverId, approved, remark);
    }

    @PutMapping("/{id}/return")
    public Result<Void> returnArchive(@PathVariable Long id) {
        return borrowService.returnArchive(id);
    }
}
