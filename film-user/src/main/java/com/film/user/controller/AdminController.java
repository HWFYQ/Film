package com.film.user.controller;

import com.film.common.entity.User;
import com.film.common.result.Result;
import com.film.common.util.JwtUtil;
import com.film.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
//跨域
@CrossOrigin
public class AdminController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        // 基础验证
        if (username == null || username.trim().isEmpty()) {
            return Result.error(400, "请输入用户名");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error(400, "请输入密码");
        }

        // 账号密码校验
        User user = userService.loginByAnyAccount(username, password);
        if (user == null) {
            return Result.error(401, "账号或密码错误");
        }

        // 验证是否为管理员
        if (!"admin".equals(user.getRole())) {
            return Result.error(403, "无管理员权限");
        }

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), username);

        // 返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("success", true);
        data.put("message", "登录成功");

        return Result.success(data);
    }

    /**
     * 获取当前管理员信息
     */
    @GetMapping("/current")
    public Result<User> getCurrentAdmin(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null) {
            return Result.unauthorized();
        }

        // 移除 Bearer 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        try {
            if (jwtUtil.validateToken(token)) {
                Integer userId = jwtUtil.getUserIdFromToken(token);
                User user = userService.getById(userId);
                if (user != null && "admin".equals(user.getRole())) {
                    user.setPassword(null);
                    return Result.success(user);
                }
            }
        } catch (Exception e) {
            return Result.unauthorized();
        }

        return Result.unauthorized();
    }

    /**
     * 更新当前管理员个人资料
     */
    @PutMapping("/profile")
    public Result<String> updateProfile(@RequestHeader(value = "Authorization", required = false) String token,
                                        @RequestBody Map<String, String> params) {
        if (token == null) {
            return Result.unauthorized();
        }

        // 移除 Bearer 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        try {
            if (jwtUtil.validateToken(token)) {
                Integer userId = jwtUtil.getUserIdFromToken(token);
                User user = userService.getById(userId);
                if (user != null && "admin".equals(user.getRole())) {
                    String email = params.get("email");
                    String phone = params.get("phone");

                    // 校验邮箱格式
                    if (email != null && !email.trim().isEmpty()) {
                        if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
                            return Result.error(400, "邮箱格式不正确");
                        }
                        user.setEmail(email.trim());
                    }

                    // 校验手机号格式
                    if (phone != null && !phone.trim().isEmpty()) {
                        if (!phone.matches("^1\\d{10}$")) {
                            return Result.error(400, "手机号格式不正确");
                        }
                        user.setPhone(phone.trim());
                    }

                    userService.updateById(user);
                    return Result.success("个人资料更新成功");
                }
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 修改当前管理员密码
     */
    @PutMapping("/password")
    public Result<String> changePassword(@RequestHeader(value = "Authorization", required = false) String token,
                                         @RequestBody Map<String, String> params) {
        if (token == null) {
            return Result.unauthorized();
        }

        // 移除 Bearer 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");

        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            return Result.error(400, "请输入当前密码");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return Result.error(400, "请输入新密码");
        }
        if (newPassword.length() < 6) {
            return Result.error(400, "新密码长度不能少于6位");
        }

        try {
            if (jwtUtil.validateToken(token)) {
                Integer userId = jwtUtil.getUserIdFromToken(token);
                User user = userService.getById(userId);
                if (user != null && "admin".equals(user.getRole())) {
                    // 验证旧密码
                    String md5OldPassword = org.springframework.util.DigestUtils
                            .md5DigestAsHex(oldPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    if (!md5OldPassword.equals(user.getPassword())) {
                        return Result.error(400, "原密码错误");
                    }

                    // 更新新密码
                    String md5NewPassword = org.springframework.util.DigestUtils
                            .md5DigestAsHex(newPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    user.setPassword(md5NewPassword);
                    userService.updateById(user);

                    return Result.success("密码修改成功");
                }
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }
}
