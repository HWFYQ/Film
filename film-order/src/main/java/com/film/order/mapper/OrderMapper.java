package com.film.order.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.film.common.entity.Order;
import com.film.order.dto.OrderDetailDTO;
import com.film.order.dto.OrderListDTO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 根据用户ID查询订单
     */
    @Select("SELECT * FROM orders WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Order> findByUserId(@Param("userId") int userId);

    /**
     * 根据用户ID分页查询订单（基础信息）
     */
    @Select("SELECT * FROM orders WHERE user_id = #{userId} ORDER BY create_time DESC")
    IPage<Order> findOrdersByUserId(Page<Order> page, @Param("userId") int userId);

    /**
     * 根据用户ID分页查询订单（包含关联信息）- 手动分页
     */
    @Select("SELECT o.id, o.order_no as orderNumber, o.user_id as userId, o.session_id as sessionId, o.seats, o.total_price as totalPrice, " +
            "o.status, o.create_time as createTime, o.expire_time as expireTime, o.pay_time as paymentTime, o.pay_type as transactionId, " +
            "m.title as movieTitle, " +
            "s.start_time as startTime, s.end_time as endTime, " +
            "c.name as cinemaName, c.address as cinemaAddress, " +
            "h.name as hallName " +
            "FROM orders o " +
            "LEFT JOIN sessions s ON o.session_id = s.id " +
            "LEFT JOIN halls h ON s.hall_id = h.id " +
            "LEFT JOIN cinemas c ON h.cinema_id = c.id " +
            "LEFT JOIN movies m ON s.movie_id = m.id " +
            "WHERE o.user_id = #{userId} ORDER BY o.create_time DESC LIMIT #{offset}, #{size}")
    List<OrderListDTO> findOrderListByUserId(@Param("userId") int userId, @Param("offset") int offset, @Param("size") int size);

    /**
     * 自定义COUNT查询（处理JOIN）
     */
    @Select("SELECT COUNT(DISTINCT o.id) FROM orders o WHERE o.user_id = #{userId}")
    long countOrderListByUserId(@Param("userId") int userId);

    /**
     * 根据订单号查询订单
     */
    @Select("SELECT * FROM orders WHERE id = #{orderNumber}")
    Order findByOrderNumber(@Param("orderNumber") String orderNumber);

    /**
     * 更新订单状态
     */
    @Update("UPDATE orders SET status = #{status}, pay_time = #{paymentTime} WHERE id = #{orderNumber}")
    int updateOrderStatus(@Param("orderNumber") String orderNumber, @Param("status") String status, @Param("paymentTime") LocalDateTime paymentTime);

    /**
     * 支付成功-更新订单状态（同时更新pay_type）
     */
    @Update("UPDATE orders SET status = #{status}, pay_time = #{paymentTime}, pay_type = #{transactionId} WHERE id = #{orderNumber}")
    int paySuccess(@Param("orderNumber") String orderNumber, @Param("status") String status, @Param("paymentTime") LocalDateTime paymentTime, @Param("transactionId") String transactionId);

    /**
     * 查询过期未支付的订单
     */
    @Select("SELECT * FROM orders WHERE status = 'pending' AND expire_time < NOW()")
    List<Order> findExpiredPendingOrders();

    /**
     * 查询已售座位
     */
    @Select("SELECT seats FROM orders WHERE session_id = #{sessionId} AND status IN ('paid', 'completed')")
    List<String> findSoldSeats(@Param("sessionId") int sessionId);

    /**
     * 查询订单详情（关联电影、场次、影院、影厅）
     */
    @Select("SELECT o.id as order_number, o.seats, o.total_price, " +
            "m.title as movie_title, " +
            "s.start_time, s.end_time, " +
            "c.name as cinema_name, c.address as cinema_address, " +
            "h.name as hall_name " +
            "FROM orders o " +
            "LEFT JOIN sessions s ON o.session_id = s.id " +
            "LEFT JOIN halls h ON s.hall_id = h.id " +
            "LEFT JOIN cinemas c ON h.cinema_id = c.id " +
            "LEFT JOIN movies m ON s.movie_id = m.id " +
            "WHERE o.id = #{orderNumber}")
    OrderDetailDTO findOrderDetail(@Param("orderNumber") String orderNumber);

    /**
     * 分页查询所有订单（用于管理员）
     */
    @Select("SELECT o.id, o.order_no as orderNumber, o.user_id as userId, o.session_id as sessionId, o.seats, o.total_price as totalPrice, " +
            "o.status, o.create_time as createTime, " +
            "m.title as movieTitle, " +
            "s.start_time as startTime, s.end_time as endTime, " +
            "c.name as cinemaName, c.address as cinemaAddress, " +
            "h.name as hallName, " +
            "u.username as username " +
            "FROM orders o " +
            "LEFT JOIN sessions s ON o.session_id = s.id " +
            "LEFT JOIN halls h ON s.hall_id = h.id " +
            "LEFT JOIN cinemas c ON h.cinema_id = c.id " +
            "LEFT JOIN movies m ON s.movie_id = m.id " +
            "LEFT JOIN users u ON o.user_id = u.id " +
            "ORDER BY o.create_time DESC LIMIT #{offset}, #{size}")
    List<OrderListDTO> findAllOrderList(@Param("offset") int offset, @Param("size") int size);

    /**
     * 分页查询订单（带搜索条件）
     */
    @Select("<script>SELECT o.id, o.order_no as orderNumber, o.user_id as userId, o.session_id as sessionId, o.seats, o.total_price as totalPrice, " +
            "o.status, o.create_time as createTime, " +
            "m.title as movieTitle, " +
            "s.start_time as startTime, s.end_time as endTime, " +
            "c.name as cinemaName, c.address as cinemaAddress, " +
            "h.name as hallName, " +
            "u.username as username " +
            "FROM orders o " +
            "LEFT JOIN sessions s ON o.session_id = s.id " +
            "LEFT JOIN halls h ON s.hall_id = h.id " +
            "LEFT JOIN cinemas c ON h.cinema_id = c.id " +
            "LEFT JOIN movies m ON s.movie_id = m.id " +
            "LEFT JOIN users u ON o.user_id = u.id " +
            "WHERE 1=1 " +
            "<if test='username != null and username != \"\"'>AND u.username LIKE CONCAT('%', #{username}, '%')</if> " +
            "<if test='movieTitle != null and movieTitle != \"\"'>AND m.title LIKE CONCAT('%', #{movieTitle}, '%')</if> " +
            "<if test='status != null and status != \"\"'>AND o.status = #{status}</if> " +
            "ORDER BY o.create_time DESC LIMIT #{offset}, #{size}</script>")
    List<OrderListDTO> findAllOrderListWithSearch(@Param("offset") int offset, @Param("size") int size,
                                                   @Param("username") String username,
                                                   @Param("movieTitle") String movieTitle,
                                                   @Param("status") String status);

    /**
     * 统计所有订单数量（用于管理员）
     */
    @Select("SELECT COUNT(*) FROM orders")
    long countAllOrderList();

    /**
     * 统计订单数量（带搜索条件）
     */
    @Select("<script>SELECT COUNT(*) FROM orders o " +
            "LEFT JOIN sessions s ON o.session_id = s.id " +
            "LEFT JOIN halls h ON s.hall_id = h.id " +
            "LEFT JOIN cinemas c ON h.cinema_id = c.id " +
            "LEFT JOIN movies m ON s.movie_id = m.id " +
            "LEFT JOIN users u ON o.user_id = u.id " +
            "WHERE 1=1 " +
            "<if test='username != null and username != \"\"'>AND u.username LIKE CONCAT('%', #{username}, '%')</if> " +
            "<if test='movieTitle != null and movieTitle != \"\"'>AND m.title LIKE CONCAT('%', #{movieTitle}, '%')</if> " +
            "<if test='status != null and status != \"\"'>AND o.status = #{status}</if></script>")
    long countAllOrderListWithSearch(@Param("username") String username,
                                      @Param("movieTitle") String movieTitle,
                                      @Param("status") String status);

    /**
     * 根据ID查询订单详情（用于管理员）
     */
    @Select("SELECT o.id, o.order_no as orderNumber, o.user_id as userId, o.session_id as sessionId, o.seats, o.total_price as totalPrice, " +
            "o.status, o.create_time as createTime, " +
            "m.title as movieTitle, " +
            "s.start_time as startTime, s.end_time as endTime, " +
            "c.name as cinemaName, c.address as cinemaAddress, " +
            "h.name as hallName, " +
            "u.username as username " +
            "FROM orders o " +
            "LEFT JOIN sessions s ON o.session_id = s.id " +
            "LEFT JOIN halls h ON s.hall_id = h.id " +
            "LEFT JOIN cinemas c ON h.cinema_id = c.id " +
            "LEFT JOIN movies m ON s.movie_id = m.id " +
            "LEFT JOIN users u ON o.user_id = u.id " +
            "WHERE o.id = #{id}")
    OrderListDTO findOrderDetailById(@Param("id") Integer id);

    /**
     * 删除订单（用于管理员）
     */
    @Delete("DELETE FROM orders WHERE id = #{id}")
    void deleteOrderById(@Param("id") Integer id);
}
