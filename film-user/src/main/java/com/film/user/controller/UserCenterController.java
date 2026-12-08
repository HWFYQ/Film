package com.film.user.controller;

import com.film.common.entity.User;
import com.film.common.result.Result;
import com.film.common.util.JwtUtil;
import com.film.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户中心控制器
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin
public class UserCenterController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    /**
     * 获取用户信息
     */
    @GetMapping("/center")
    public Result<User> getUserCenter(@RequestHeader(value = "Authorization", required = false) String token) {
        // 验证Token是否存在
        if (token == null) {
            return Result.unauthorized();
        }

        // 移除 Bearer 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        try {
            if (jwtUtil.validateToken(token)) {
                //验证 Token 并提取用户ID
                Integer userId = jwtUtil.getUserIdFromToken(token);
                User user = userService.getById(userId);
                if (user != null) {
                    //隐藏密码后返回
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
     * 更新用户信息
     */
    @PutMapping("/center")
    public Result<String> updateUserCenter(@RequestHeader(value = "Authorization", required = false) String token,
                                           @RequestBody User user) {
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
                user.setId(userId);
                boolean success = userService.updateUser(user);
                if (success) {
                    return Result.success("更新成功");
                }
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 修改密码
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

        // 参数验证
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");

        // 参数密码
        if (oldPassword == null || newPassword == null) {
            return Result.error(400, "请输入完整信息");
        }

        try {
            // 验证Token有效性并提取用户ID
            if (jwtUtil.validateToken(token)) {
                Integer userId = jwtUtil.getUserIdFromToken(token);
                // 根据用户ID查询数据库中的用户信息
                User user = userService.getById(userId);

                if (user != null) {
                    // 步骤1：验证旧密码是否正确
                    // 将用户输入的明文密码转换为MD5哈希值（与数据库中存储的格式一致）
                    String md5OldPassword = org.springframework.util.DigestUtils.md5DigestAsHex(
                            oldPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    // 比对计算出的MD5值与数据库中的密码是否匹配
                    if (!md5OldPassword.equals(user.getPassword())) {
                        return Result.error(400, "原密码错误");
                    }

                    // 步骤2：将新密码转换为MD5加密后存储
                    String md5NewPassword = org.springframework.util.DigestUtils.md5DigestAsHex(
                            newPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    // 设置加密后的新密码到用户对象
                    user.setPassword(md5NewPassword);
                    // 步骤3：调用Service层更新数据库中的密码字段
                    userService.updateUser(user);

                    return Result.success("密码修改成功");
                }
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 更新头像
     */
    @PutMapping("/avatar")
    public Result<String> updateAvatar(@RequestHeader(value = "Authorization", required = false) String token,
                                       @RequestBody Map<String, String> params) {
        if (token == null) {
            return Result.unauthorized();
        }

        // 移除 Bearer 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        String avatarBase64 = params.get("avatarBase64");
        if (avatarBase64 == null || avatarBase64.length() < 100) {
            return Result.error(400, "无效的头像数据");
        }

        try {
            // 验证Token有效性并提取用户ID
            if (jwtUtil.validateToken(token)) {
                Integer userId = jwtUtil.getUserIdFromToken(token);
                // 根据用户ID查询数据库中的用户信息
                User user = userService.getById(userId);
                if (user != null) {
                    // 将Base64编码的头像数据设置到用户对象
                    user.setAvatar(avatarBase64);
                    // 调用Service层更新数据库中的头像字段
                    userService.updateUser(user);
                    return Result.success("头像更新成功");
                }
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 登出
     * @RequestHeader ：从 HTTP 请求头中提取指定字段的值
     * @PostMapping：将 HTTP POST 请求映射到控制器方法。
     */
    @PostMapping("/logout")
    public Result<String> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        // 如果使用Redis存储Token，可以在这里删除
        return Result.success("登出成功");
    }
    }
