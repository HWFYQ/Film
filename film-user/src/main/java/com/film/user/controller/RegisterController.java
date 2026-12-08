package com.film.user.controller;

import com.film.common.entity.User;
import com.film.common.result.Result;
import com.film.user.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 注册控制器
 */
@RestController
@RequestMapping("/api/user")
//Lombok 注解：自动生成包含所有 final 字段的构造器
@RequiredArgsConstructor
//Lombok 注解 自动生成日志对象 log
@Slf4j
//解决前后端分离时的跨域问题
@CrossOrigin
public class RegisterController {

    private final UserService userService;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String VERIFY_CODE_KEY = "register_verify_code:";
    private static final int VERIFY_CODE_EXPIRE = 10; // 10分钟

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody Map<String, String> params, HttpSession session) {
        String username = params.get("username");
        String password = params.get("password");
        String confirmPassword = params.get("confirmPassword");
        String phone = params.get("phone");
        String email = params.get("email");
        String verifyCode = params.get("verifyCode");

        // 1. 基础验证
        if (username == null || username.trim().isEmpty()) {
            return Result.error(400, "请输入用户名");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error(400, "请输入密码");
        }
        if (!password.equals(confirmPassword)) {
            return Result.error(400, "两次密码输入不一致");
        }
        if (password.length() < 6) {
            return Result.error(400, "密码长度不能少于6位");
        }

        // 2. 验证码校验
        if (phone != null && !phone.isEmpty()) {
            String storedCode = (String) redisTemplate.opsForValue().get(VERIFY_CODE_KEY + phone);
            if (storedCode == null || !storedCode.equalsIgnoreCase(verifyCode)) {
                return Result.error(400, "验证码错误或已过期");
            }
            redisTemplate.delete(VERIFY_CODE_KEY + phone);
        }

        // 3. 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setPhone(phone);
        user.setEmail(email);

        try {
            boolean success = userService.register(user);
            if (success) {
                return Result.success("注册成功");
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.error("注册失败");
    }

    /**
     * 发送注册验证码
     */
    @GetMapping("/sendcode")
    public Result<String> sendVerifyCode(@RequestParam String phone) {
        // 生成6位数字验证码
        String code = String.format("%06d", (int) ((Math.random() * 9 + 1) * 100000));

        // 存入Redis
        redisTemplate.opsForValue().set(VERIFY_CODE_KEY + phone, code, VERIFY_CODE_EXPIRE, TimeUnit.MINUTES);

        log.info("========== 注册验证码: 手机号={}, 验证码={} ==========", phone, code);
        log.warn("[开发环境] 验证码已生成，请使用该验证码完成注册: {}", code);

        // 开发模式：返回验证码（生产环境应删除此字段，改为调用短信网关）
        return Result.success("验证码已发送", code);
    }


    /**
     * 检查账号是否已存在
     */
    @GetMapping("/check")
    public Result<Boolean> checkAccount(@RequestParam String account) {
        boolean exists = userService.checkAccountExists(account);
        return Result.success(exists);
    }
}
