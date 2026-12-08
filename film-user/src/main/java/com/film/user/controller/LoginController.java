package com.film.user.controller;

import com.film.common.entity.User;
import com.film.common.result.Result;
import com.film.common.util.JwtUtil;
import com.film.common.util.VerifyCodeUtil;
import com.film.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 登录控制器
 */
@RestController
@RequestMapping("/api/user")
//自动生成包含所有 final 字段和 @NonNull 字段的构造器
@RequiredArgsConstructor
//允许跨域请求（前端后端接口不同，属于跨域）
@CrossOrigin
public class LoginController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String VERIFY_CODE_KEY = "verify_code:";
    private static final int VERIFY_CODE_EXPIRE = 5; // 5分钟

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String account = params.get("account");
        String password = params.get("password");
        String inputCode = params.get("verifyCode");
        String rememberMe = params.get("rememberMe");
        String verifyToken = params.get("verifyToken");

        // 1. 基础验证
        if (account == null || account.trim().isEmpty()) {
            return Result.error(400, "请输入账号");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error(400, "请输入密码");
        }
        if (inputCode == null || inputCode.trim().isEmpty()) {
            return Result.error(400, "请输入验证码");
        }

        // 2. 验证码校验（从Redis获取）
        String storedCode = null;
        if (verifyToken != null && !verifyToken.isEmpty()) {
            storedCode = (String) redisTemplate.opsForValue().get(VERIFY_CODE_KEY + verifyToken);
        }
        
        if (storedCode == null || !storedCode.equalsIgnoreCase(inputCode)) {
            return Result.error(400, "验证码错误");
        }
        // 验证成功后删除验证码
        redisTemplate.delete(VERIFY_CODE_KEY + verifyToken);

        // 3. 账号密码校验
        User user = userService.loginByAnyAccount(account, password);
        if (user == null) {
            return Result.error(401, "账号或密码错误");
        }

        // 4. 生成Token
        String token = jwtUtil.generateToken(user.getId(), account);

        // 5. 处理记住我
        if ("on".equals(rememberMe)) {
            redisTemplate.opsForValue().set("user:remember:" + user.getId(),
                    user.getId() + ":" + password, 7, TimeUnit.DAYS);
        }

        // 6. 返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);

        return Result.success(data);
    }

    /**
     * 自动登录（Cookie记住我）
     */
    @GetMapping("/auto-login")
    public Result<Map<String, Object>> autoLogin(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token != null && jwtUtil.validateToken(token)) {
            Integer userId = jwtUtil.getUserIdFromToken(token);
            User user = userService.getById(userId);
            if (user != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("token", token);
                data.put("user", user);
                return Result.success(data);
            }
        }
        return Result.unauthorized();
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/current")
    public Result<User> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null) {
            return Result.unauthorized();
        }

        try {
            if (jwtUtil.validateToken(token)) {
                Integer userId = jwtUtil.getUserIdFromToken(token);
                User user = userService.getById(userId);
                if (user != null) {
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
     * 发送验证码（登录）
     */
    @GetMapping("/verifycode")
    public Result<Map<String, Object>> getVerifyCode() {
        Map<String, Object> codeData = VerifyCodeUtil.generate4DigitCode();
        String code = (String) codeData.get("code");
        // 生成唯一token关联验证码
        String verifyToken = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        // 将验证码存入Redis
        redisTemplate.opsForValue().set(VERIFY_CODE_KEY + verifyToken, code, VERIFY_CODE_EXPIRE, TimeUnit.MINUTES);
        // 返回token给前端
        codeData.put("verifyToken", verifyToken);
        return Result.success(codeData);
    }
}
