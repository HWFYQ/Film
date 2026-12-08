package com.film.user.controller;

import com.film.common.result.Result;
import com.film.common.util.JwtUtil;
import com.film.user.service.WishService;
import com.film.user.vo.WishVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 想看控制器
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin
public class WishController {

    private final WishService wishService;
    private final JwtUtil jwtUtil;

    /**
     * 获取用户收藏列表（分页）
     */
    @GetMapping("/wishes")
    public Result<Map<String, Object>> getWishList(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {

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
                Map<String, Object> result = wishService.getWishList(userId, pageNum, pageSize);
                return Result.success(result);
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 切换想看状态
     */
    @PostMapping("/wish/{movieId}")
    public Result<Map<String, Object>> toggleWish(
            @PathVariable Integer movieId,
            @RequestHeader(value = "Authorization", required = false) String token) {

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
                boolean isWished = wishService.toggleWish(userId, movieId);

                Map<String, Object> data = new HashMap<>();
                data.put("isWished", isWished);

                return Result.success(data);
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 检查是否已添加想看
     */
    @GetMapping("/wish/{movieId}")
    public Result<Map<String, Object>> checkWish(
            @PathVariable Integer movieId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        Map<String, Object> data = new HashMap<>();

        if (token == null) {
            data.put("isWished", false);
            return Result.success(data);
        }

        // 移除 Bearer 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        try {
            if (jwtUtil.validateToken(token)) {
                Integer userId = jwtUtil.getUserIdFromToken(token);
                boolean isWished = wishService.isWished(userId, movieId);
                data.put("isWished", isWished);
                return Result.success(data);
            }
        } catch (Exception e) {
            data.put("isWished", false);
            return Result.success(data);
        }

        data.put("isWished", false);
        return Result.success(data);
    }
}
