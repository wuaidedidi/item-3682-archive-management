package com.archive.service;

import com.archive.common.PageResult;
import com.archive.common.Result;
import com.archive.dto.*;
import com.archive.entity.User;
import com.archive.mapper.UserMapper;
import com.archive.security.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Result<Map<String, Object>> login(LoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            logger.warn("登录失败: 用户 {} 不存在", request.getUsername());
            return Result.error("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            logger.warn("登录失败: 用户 {} 已被禁用", request.getUsername());
            return Result.error("该账号已被禁用");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            logger.warn("登录失败: 用户 {} 密码错误", request.getUsername());
            return Result.error("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getId(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", sanitizeUser(user));
        logger.info("用户 {} 登录成功", user.getUsername());
        return Result.success("登录成功", data);
    }

    public Result<Void> register(RegisterRequest request) {
        User existing = userMapper.findByUsername(request.getUsername());
        if (existing != null) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole("user");
        user.setStatus(1);
        user.setDeleted(0);
        userMapper.insert(user);

        logger.info("用户 {} 注册成功", user.getUsername());
        return Result.success("注册成功", null);
    }

    public Result<Map<String, Object>> getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        Map<String, Object> data = sanitizeUser(user);
        return Result.success(data);
    }

    public Result<Void> updateProfile(Long userId, UserUpdateRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (StringUtils.hasText(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (StringUtils.hasText(request.getAvatar())) {
            user.setAvatar(request.getAvatar());
        }

        userMapper.updateById(user);
        logger.info("用户 {} 更新个人信息成功", user.getUsername());
        return Result.success("更新成功", null);
    }

    public Result<Void> updatePassword(Long userId, PasswordUpdateRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            return Result.error("旧密码错误");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
        logger.info("用户 {} 修改密码成功", user.getUsername());
        return Result.success("密码修改成功", null);
    }

    public Result<PageResult<Map<String, Object>>> listUsers(int page, int size, String username, String role, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.and(w -> w.like(User::getUsername, username).or().like(User::getNickname, username));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> pageParam = new Page<>(page, size);
        Page<User> result = userMapper.selectPage(pageParam, wrapper);

        PageResult<Map<String, Object>> pageResult = new PageResult<>(
                result.getRecords().stream().map(this::sanitizeUser).toList(),
                result.getTotal(), result.getCurrent(), result.getSize()
        );
        return Result.success(pageResult);
    }

    public Result<Void> updateUser(Long id, UserUpdateRequest request, Long currentUserId) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (id.equals(currentUserId)) {
            if (request.getRole() != null && !request.getRole().equals(user.getRole())) {
                return Result.error("不能修改自己的角色");
            }
            if (request.getStatus() != null && request.getStatus() == 0) {
                return Result.error("不能禁用自己的账号");
            }
        }

        if (StringUtils.hasText(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (StringUtils.hasText(request.getRole())) {
            user.setRole(request.getRole());
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }

        userMapper.updateById(user);
        logger.info("管理员更新用户 {} 信息成功", user.getUsername());
        return Result.success("更新成功", null);
    }

    public Result<Void> deleteUser(Long id, Long currentUserId) {
        if (id.equals(currentUserId)) {
            return Result.error("不能删除自己的账号");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        userMapper.deleteById(id);
        logger.info("删除用户 {} 成功", user.getUsername());
        return Result.success("删除成功", null);
    }

    public Result<Void> resetPassword(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
        logger.info("重置用户 {} 密码成功", user.getUsername());
        return Result.success("密码已重置为 123456", null);
    }

    public long countTotal() {
        return userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getDeleted, 0));
    }

    private Map<String, Object> sanitizeUser(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("nickname", user.getNickname());
        map.put("email", user.getEmail());
        map.put("phone", user.getPhone());
        map.put("avatar", user.getAvatar());
        map.put("role", user.getRole());
        map.put("status", user.getStatus());
        map.put("createTime", user.getCreateTime());
        return map;
    }
}
