package com.film.order.controller;

import com.film.common.entity.Order;
import com.film.common.result.Result;
import com.film.common.util.JwtUtil;
import com.film.order.dto.OrderDetailDTO;
import com.film.order.dto.OrderListDTO;
import com.film.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
@CrossOrigin
public class OrderController {

    private final OrderService orderService;
    private final JwtUtil jwtUtil;

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public Result<Map<String, Object>> createOrder(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody Order order) {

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
                order.setUserId(userId);

                Order createdOrder = orderService.createOrder(order);

                Map<String, Object> data = new HashMap<>();
                data.put("orderNumber", createdOrder.getOrderNumber());
                data.put("expireTime", createdOrder.getExpireTime());

                return Result.success(data);
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 获取用户订单列表（不分页）
     */
    @GetMapping("/list")
    public Result<List<Order>> getOrderList(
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
                List<Order> orders = orderService.findByUserId(userId);
                return Result.success(orders);
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 获取用户订单列表（分页）
     */
    @GetMapping("/my")
    public Result<IPage<OrderListDTO>> getUserOrders(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        System.out.println("DEBUG - 进入getUserOrders方法");
        System.out.println("DEBUG - 接收到的Authorization头: " + (token == null ? "null" : token));

        if (token == null) {
            System.out.println("DEBUG - token为空，返回未授权");
            return Result.unauthorized();
        }

        // 移除 Bearer 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
            System.out.println("DEBUG - 移除Bearer前缀后的token: " + token);
        }

        try {
            System.out.println("DEBUG - 开始验证token");
            boolean isValid = jwtUtil.validateToken(token);
            System.out.println("DEBUG - token验证结果: " + isValid);
            
            if (isValid) {
                Integer userId = jwtUtil.getUserIdFromToken(token);
                System.out.println("DEBUG - 用户ID: " + userId);
                System.out.println("DEBUG - 页码: " + page + ", 每页数量: " + pageSize);
                Page<OrderListDTO> pageParam = new Page<>(page, pageSize);
                IPage<OrderListDTO> orderPage = orderService.findOrderListByUserId(pageParam, userId);
                System.out.println("DEBUG - 查询结果总数: " + orderPage.getTotal());
                System.out.println("DEBUG - 查询结果记录数: " + orderPage.getRecords().size());
                return Result.success(orderPage);
            } else {
                System.out.println("DEBUG - token验证失败，返回未授权");
            }
        } catch (Exception e) {
            System.out.println("DEBUG - 异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/detail/{orderNumber}")
    public Result<OrderDetailDTO> getOrderDetail(
            @PathVariable String orderNumber,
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
                OrderDetailDTO orderDetail = orderService.findOrderDetail(orderNumber);
                if (orderDetail == null) {
                    return Result.notFound();
                }
                return Result.success(orderDetail);
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel/{orderNumber}")
    public Result<String> cancelOrder(
            @PathVariable String orderNumber,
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
                boolean success = orderService.cancelOrder(orderNumber);
                if (success) {
                    return Result.success("订单已取消");
                }
                return Result.error("取消失败");
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }


    /**
     * 获取已售座位
     */
    @GetMapping("/seats/{sessionId}")
    public Result<List<String>> getSoldSeats(@PathVariable Integer sessionId) {
        List<String> soldSeats = orderService.findSoldSeats(sessionId);
        return Result.success(soldSeats);
    }

    /**
     * 测试接口 - 直接查询用户订单（跳过JWT验证，用于测试）
     */
    @GetMapping("/test/{userId}")
    public Result<IPage<OrderListDTO>> testOrderList(@PathVariable Integer userId,
                                                     @RequestParam(defaultValue = "1") Integer page,
                                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        System.out.println("DEBUG - 测试接口，用户ID: " + userId);
        System.out.println("DEBUG - 页码: " + page + ", 每页数量: " + pageSize);
        Page<OrderListDTO> pageParam = new Page<>(page, pageSize);
        IPage<OrderListDTO> orderPage = orderService.findOrderListByUserId(pageParam, userId);
        System.out.println("DEBUG - 查询结果总数: " + orderPage.getTotal());
        System.out.println("DEBUG - 查询结果记录数: " + orderPage.getRecords().size());
        return Result.success(orderPage);
    }
}
