package com.film.user.controller;

import com.film.common.result.Result;
import com.film.user.mapper.DashboardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘数据控制器
 */
@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
@CrossOrigin
public class DashboardController {

    private final DashboardMapper dashboardMapper;

    private Integer getOrDefault(Integer value, Integer defaultValue) {
        return value != null ? value : defaultValue;
    }

    private Double getOrDefault(Double value, Double defaultValue) {
        return value != null ? value : defaultValue;
    }

    /**
     * 获取统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        int totalOrders = getOrDefault(dashboardMapper.countOrders(), 0);
        int completedOrders = getOrDefault(dashboardMapper.countCompletedOrders(), 0);
        double completionRate = totalOrders > 0 ? Math.round(completedOrders * 1000.0 / totalOrders) / 10.0 : 0.0;
        
        stats.put("userCount", getOrDefault(dashboardMapper.countUsers(), 0));
        stats.put("movieCount", getOrDefault(dashboardMapper.countMovies(), 0));
        stats.put("cinemaCount", getOrDefault(dashboardMapper.countCinemas(), 0));
        stats.put("sessionCount", getOrDefault(dashboardMapper.countSessions(), 0));
        stats.put("commentCount", getOrDefault(dashboardMapper.countComments(), 0));
        stats.put("orderCount", totalOrders);
        stats.put("completedOrderCount", completedOrders);
        stats.put("completionRate", completionRate);
        stats.put("totalSales", getOrDefault(dashboardMapper.sumTotalSales(), 0.0));

        return Result.success(stats);
    }

    /**
     * 获取最近订单
     */
    @GetMapping("/recentOrders")
    public Result<List<Map<String, Object>>> getRecentOrders() {
        List<Map<String, Object>> orders = dashboardMapper.getRecentOrders();
        
        return Result.success(orders);
    }

    /**
     * 获取热销电影 Top 10
     */
    @GetMapping("/topMovies")
    public Result<List<Map<String, Object>>> getTopMovies() {
        List<Map<String, Object>> movies = dashboardMapper.getTopMovies();
        return Result.success(movies);
    }

    /**
     * 获取月度销售额
     */
    @GetMapping("/monthlySales")
    public Result<List<Map<String, Object>>> getMonthlySales() {
        List<Map<String, Object>> sales = dashboardMapper.getMonthlySales();
        return Result.success(sales);
    }

    /**
     * 获取热销产品 Top 5
     */
    @GetMapping("/hotProducts")
    public Result<List<Map<String, Object>>> getHotProducts() {
        List<Map<String, Object>> products = dashboardMapper.getHotProducts();
        return Result.success(products);
    }
}