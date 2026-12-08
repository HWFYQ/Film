package com.film.order.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.film.common.entity.Order;
import com.film.order.dto.OrderDetailDTO;
import com.film.order.dto.OrderListDTO;

import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 创建订单
     */
    Order createOrder(Order order);

    /**
     * 根据用户ID查询订单列表
     */
    List<Order> findByUserId(int userId);

    /**
     * 根据用户ID分页查询订单列表（基础信息）
     */
    IPage<Order> findOrdersByUserId(Page<Order> page, int userId);

    /**
     * 根据用户ID分页查询订单列表（包含关联信息）
     */
    IPage<OrderListDTO> findOrderListByUserId(Page<OrderListDTO> page, int userId);

    /**
     * 根据订单号查询订单
     */
    Order findByOrderNumber(String orderNumber);

    /**
     * 查询订单详情（关联电影、场次、影院、影厅）
     */
    OrderDetailDTO findOrderDetail(String orderNumber);

    /**
     * 更新订单状态
     */
    boolean updateOrderStatus(String orderNumber, String status);

    /**
     * 支付成功回调
     */
    boolean paySuccess(String orderNumber, String transactionId);

    /**
     * 取消订单
     */
    boolean cancelOrder(String orderNumber);

    /**
     * 查询已售座位
     */
    List<String> findSoldSeats(int sessionId);

    /**
     * 取消过期订单
     */
    void cancelExpiredOrders();

    /**
     * 分页查询所有订单列表（用于管理员）
     */
    IPage<OrderListDTO> findAllOrderList(Page<OrderListDTO> page, String username, String movieTitle, String status);

    /**
     * 根据ID查询订单详情（用于管理员）
     */
    OrderListDTO findOrderDetailById(Integer id);

    /**
     * 删除订单（用于管理员）
     */
    void deleteOrder(Integer id);
}
