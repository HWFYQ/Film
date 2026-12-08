package com.film.order.controller;

import com.film.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 确认订单控制器
 */
@RestController
@RequestMapping("/api/confirm")
@RequiredArgsConstructor
@CrossOrigin
public class ConfirmController {

    /**
     * 确认订单页面数据
     */
    @GetMapping("/page")
    public Result<Map<String, Object>> getConfirmPage(
            @RequestParam Integer sessionId,
            @RequestParam String seats,
            @RequestHeader(value = "Authorization", required = false) String token) {

        // TODO: 需要调用cinema-service和movie-service获取场次和电影信息

        Map<String, Object> data = new HashMap<>();
        // 简化处理，实际需要从各服务获取

        return Result.success(data);
    }
}
