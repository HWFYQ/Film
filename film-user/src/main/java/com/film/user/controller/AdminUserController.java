package com.film.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.film.common.entity.User;
import com.film.common.result.Result;
import com.film.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    /**
     * 获取用户列表（分页 + 搜索）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getUserList(
            @RequestParam(defaultValue = "1") int p,
            @RequestParam(defaultValue = "10") int s,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email) {
        
        Map<String, Object> result = new HashMap<>();
        int pageSize = s;
        
        Page<User> page = new Page<>(p, pageSize);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        
        // 高级搜索：单字段模糊匹配（组合查询 = 各条件 AND）
        if (username != null && !username.trim().isEmpty()) {
            queryWrapper.like(User::getUsername, username.trim());
        }
        if (phone != null && !phone.trim().isEmpty()) {
            queryWrapper.like(User::getPhone, phone.trim());
        }
        if (email != null && !email.trim().isEmpty()) {
            queryWrapper.like(User::getEmail, email.trim());
        }
        
        // 如果没传高级搜索字段，走关键字全字段模糊搜索（兼容旧的搜索方式）
        if ((username == null || username.trim().isEmpty())
                && (phone == null || phone.trim().isEmpty())
                && (email == null || email.trim().isEmpty())
                && keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            queryWrapper.and(w -> w
                .like(User::getUsername, kw)
                .or()
                .like(User::getEmail, kw)
                .or()
                .like(User::getPhone, kw)
            );
        }
        
        // 按创建时间降序排列
        queryWrapper.orderByDesc(User::getCreateTime);
        
        IPage<User> pageResult = userService.page(page, queryWrapper);
        
        // 清除敏感信息
        pageResult.getRecords().forEach(user -> user.setPassword(null));
        
        result.put("list", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", p);
        result.put("totalPages", pageResult.getPages());
        
        return Result.success(result);
    }

    /**
     * 获取单个用户信息
     */
    @GetMapping("/edit")
    public Result<User> getUser(@RequestParam Integer id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null); // 不返回密码
            return Result.success(user);
        }
        return Result.error(404, "用户不存在");
    }

    /**
     * 更新用户信息
     */
    @PostMapping("/update")
    public Result<String> updateUser(@RequestBody User user) {
        if (user.getId() == null) {
            return Result.error(400, "参数错误");
        }
        User existing = userService.getById(user.getId());
        if (existing == null) {
            return Result.error(404, "用户不存在");
        }
        // 只更新允许修改的字段
        existing.setUsername(user.getUsername());
        existing.setEmail(user.getEmail());
        existing.setPhone(user.getPhone());
        existing.setRole(user.getRole());
        userService.updateById(existing);
        return Result.success("更新成功");
    }

    /**
     * 新增用户
     */
    @PostMapping("/add")
    public Result<String> addUser(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        String email = params.get("email");
        String phone = params.get("phone");
        String role = params.get("role");

        // 基础验证
        if (username == null || username.trim().isEmpty()) {
            return Result.error(400, "请输入用户名");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error(400, "请输入密码");
        }
        if (password.length() < 6) {
            return Result.error(400, "密码长度不能少于6位");
        }

        // 检查账号是否已存在
        if (userService.checkAccountExists(username.trim())) {
            return Result.error(400, "用户名已存在");
        }
        if (phone != null && !phone.trim().isEmpty() && userService.checkAccountExists(phone.trim())) {
            return Result.error(400, "手机号已被注册");
        }
        if (email != null && !email.trim().isEmpty() && userService.checkAccountExists(email.trim())) {
            return Result.error(400, "邮箱已被注册");
        }

        // 手机号格式校验
        String validPhone = "";
        if (phone != null && !phone.trim().isEmpty()) {
            String phoneTrimmed = phone.trim();
            if (phoneTrimmed.matches("^1\\d{10}$")) {
                validPhone = phoneTrimmed;
            } else {
                return Result.error(400, "手机号格式不正确，请输入11位手机号");
            }
        }

        // 创建用户
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(password.trim());
        user.setEmail(email != null ? email.trim() : "");
        user.setPhone(validPhone);
        user.setRole(role != null && !role.trim().isEmpty() ? role.trim() : "user");

        try {
            boolean success = userService.register(user);
            if (success) {
                return Result.success("新增用户成功");
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.error("新增用户失败");
    }

    /**
     * 删除用户
     */
    @GetMapping("/delete")
    public Result<String> deleteUser(@RequestParam Integer id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        if ("admin".equals(user.getRole())) {
            return Result.error(403, "无法删除管理员");
        }
        userService.removeById(id);
        return Result.success("删除成功");
    }
}
