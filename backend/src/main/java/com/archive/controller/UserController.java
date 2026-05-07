package com.archive.controller;

import com.archive.common.PageResult;
import com.archive.common.Result;
import com.archive.dto.PasswordUpdateRequest;
import com.archive.dto.UserUpdateRequest;
import com.archive.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return userService.getUserInfo(userId);
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(Authentication auth, @RequestBody UserUpdateRequest request) {
        Long userId = (Long) auth.getPrincipal();
        return userService.updateProfile(userId, request);
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(Authentication auth, @Valid @RequestBody PasswordUpdateRequest request) {
        Long userId = (Long) auth.getPrincipal();
        return userService.updatePassword(userId, request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<Map<String, Object>>> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {
        return userService.listUsers(page, size, username, role, status);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody UserUpdateRequest request,
                                   Authentication auth) {
        Long currentUserId = (Long) auth.getPrincipal();
        return userService.updateUser(id, request, currentUserId);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteUser(@PathVariable Long id, Authentication auth) {
        Long currentUserId = (Long) auth.getPrincipal();
        return userService.deleteUser(id, currentUserId);
    }

    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> resetPassword(@PathVariable Long id) {
        return userService.resetPassword(id);
    }
}
