package com.film.order.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.film.common.constant.OrderStatus;
import com.film.common.entity.Order;
import com.film.common.util.OrderNumberUtil;
import com.film.order.dto.OrderDetailDTO;
import com.film.order.dto.OrderListDTO;
import com.film.order.mapper.OrderMapper;
import com.film.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 订单服务实现类
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderMapper orderMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${order.expire-minutes:15}")
    private int orderExpireMinutes;

    @Override
    @Transactional
    public Order createOrder(Order order) {
        // 生成订单号（作为订单ID）
        String orderNumber = OrderNumberUtil.generateOrderNumber();
        order.setId(orderNumber);
        order.setOrderNumber(orderNumber);

        // 设置订单状态
        order.setStatus(OrderStatus.PENDING);

        // 设置过期时间
        order.setExpireTime(LocalDateTime.now().plusMinutes(orderExpireMinutes));

        // 设置创建时间
        order.setCreateTime(LocalDateTime.now());

        // 保存订单
        orderMapper.insert(order);

        // 存储到Redis，设置过期时间
        redisTemplate.opsForValue().set("order:pending:" + orderNumber, orderNumber,
                orderExpireMinutes, TimeUnit.MINUTES);

        return order;
    }

    @Override
    public List<Order> findByUserId(int userId) {
        return orderMapper.findByUserId(userId);
    }

    @Override
    public IPage<Order> findOrdersByUserId(Page<Order> page, int userId) {
        return orderMapper.findOrdersByUserId(page, userId);
    }

    @Override
    public IPage<OrderListDTO> findOrderListByUserId(Page<OrderListDTO> page, int userId) {
        // 手动计算总数
        long total = orderMapper.countOrderListByUserId(userId);
        page.setTotal(total);
        
        // 计算偏移量
        int offset = (int) ((page.getCurrent() - 1) * page.getSize());
        
        // 查询当前页数据（手动分页）
        List<OrderListDTO> records = orderMapper.findOrderListByUserId(userId, offset, (int) page.getSize());
        page.setRecords(records);
        
        return page;
    }


    @Override
    public Order findByOrderNumber(String orderNumber) {
        Order order = orderMapper.findByOrderNumber(orderNumber);
        // 兜底：如果 order_no 为空，用 id 作为订单号
        if (order != null && (order.getOrderNumber() == null || order.getOrderNumber().isEmpty())) {
            order.setOrderNumber(order.getId());
        }
        return order;
    }

    // 查询订单详情
    @Override
    public OrderDetailDTO findOrderDetail(String orderNumber) {
        return orderMapper.findOrderDetail(orderNumber);
    }

    // 更新订单状态
    @Override
    @Transactional
    public boolean updateOrderStatus(String orderNumber, String status) {
        return orderMapper.updateOrderStatus(orderNumber, status, LocalDateTime.now()) > 0;
    }

    // 支付成功
    @Override
    @Transactional
    public boolean paySuccess(String orderNumber, String transactionId) {
        Order order = orderMapper.findByOrderNumber(orderNumber);
        if (order == null || !OrderStatus.PENDING.equals(order.getStatus())) {
            return false;
        }

        // 使用自定义SQL直接更新，不依赖实体类字段映射
        int updated = orderMapper.paySuccess(orderNumber, OrderStatus.PAID, LocalDateTime.now(), transactionId);

        // 删除Redis中的pending订单
        redisTemplate.delete("order:pending:" + orderNumber);

        return updated > 0;
    }

    // 取消订单
    @Override
    @Transactional
    public boolean cancelOrder(String orderNumber) {
        Order order = orderMapper.findByOrderNumber(orderNumber);
        if (order == null) {
            return false;
        }

        order.setStatus(OrderStatus.CANCELLED);

        // 删除Redis中的pending订单
        redisTemplate.delete("order:pending:" + orderNumber);

        return orderMapper.updateById(order) > 0;
    }

    // 查询已售座位
    @Override
    public List<String> findSoldSeats(int sessionId) {
        List<String> soldSeats = orderMapper.findSoldSeats(sessionId);
        List<String> result = new ArrayList<>();
        for (String seats : soldSeats) {
            if (seats != null && !seats.isEmpty()) {
                String[] seatArray = seats.split(",");
                for (String seat : seatArray) {
                    result.add(seat.trim());
                }
            }
        }
        return result;
    }

    // 取消已过期的订单
    @Override
    @Transactional
    public void cancelExpiredOrders() {
        List<Order> expiredOrders = orderMapper.findExpiredPendingOrders();
        for (Order order : expiredOrders) {
            order.setStatus(OrderStatus.EXPIRED);
            orderMapper.updateById(order);
        }
    }

    // 高级查询
    @Override
    public IPage<OrderListDTO> findAllOrderList(Page<OrderListDTO> page, String username, String movieTitle, String status) {
        long total = orderMapper.countAllOrderListWithSearch(username, movieTitle, status);
        page.setTotal(total);
        
        int offset = (int) ((page.getCurrent() - 1) * page.getSize());
        List<OrderListDTO> records = orderMapper.findAllOrderListWithSearch(offset, (int) page.getSize(), username, movieTitle, status);
        page.setRecords(records);
        
        return page;
    }

    // 订单详情
    @Override
    public OrderListDTO findOrderDetailById(Integer id) {
        return orderMapper.findOrderDetailById(id);
    }
// 删除订单
    @Override
    @Transactional
    public void deleteOrder(Integer id) {
        orderMapper.deleteOrderById(id);
    }
}
