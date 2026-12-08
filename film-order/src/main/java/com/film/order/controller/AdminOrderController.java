package com.film.order.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.film.common.entity.Order;
import com.film.common.result.Result;
import com.film.order.dto.OrderListDTO;
import com.film.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员订单管理控制器
 */
@RestController
@RequestMapping("/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    /**
     * 获取订单列表（分页 + 多条件组合模糊查询）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getOrderList(
            @RequestParam(defaultValue = "1") int p,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String movieTitle,
            @RequestParam(required = false) String status) {
        
        Page<OrderListDTO> page = new Page<>(p, size);
        IPage<OrderListDTO> pageResult = orderService.findAllOrderList(page, username, movieTitle, status);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", p);
        result.put("totalPages", pageResult.getPages());
        
        return Result.success(result);
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/detail")
    public Result<OrderListDTO> getOrderDetail(@RequestParam Integer id) {
        OrderListDTO orderDetail = orderService.findOrderDetailById(id);
        if (orderDetail != null) {
            return Result.success(orderDetail);
        }
        return Result.error(404, "订单不存在");
    }

    /**
     * 删除订单
     */
    @GetMapping("/delete")
    public Result<String> deleteOrder(@RequestParam Integer id) {
        orderService.deleteOrder(id);
        return Result.success("删除成功");
    }
}
