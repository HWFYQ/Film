package com.film.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

/**
 * Dashboard统计数据Mapper
 */
@Mapper
public interface DashboardMapper {

    //统计普通用户数量
    @Select("SELECT COUNT(*) as count FROM users WHERE role = 'user'")
    Integer countUsers();

    //统计电影总数
    @Select("SELECT COUNT(*) as count FROM movies")
    Integer countMovies();

    @Select("SELECT COUNT(*) as count FROM cinemas")
    Integer countCinemas();

    @Select("SELECT COUNT(*) as count FROM sessions")
    Integer countSessions();

    @Select("SELECT COUNT(*) as count FROM comments")
    Integer countComments();

    @Select("SELECT COUNT(*) as count FROM orders")
    Integer countOrders();

    //统计已完成订单数
    @Select("SELECT COUNT(*) as count FROM orders WHERE status IN ('paid', 'completed')")
    Integer countCompletedOrders();

    //统计总销售额
    @Select("SELECT COALESCE(SUM(total_price), 0) as total FROM orders WHERE status IN ('paid', 'completed')")
    Double sumTotalSales();

    //最近订单列表
    @Select("SELECT o.id as orderNumber, o.total_price, o.status, o.create_time, " +
            "u.username as userName, m.title as movieName " +
            "FROM orders o " +
            "LEFT JOIN users u ON o.user_id = u.id " +
            "LEFT JOIN sessions s ON o.session_id = s.id " +
            "LEFT JOIN movies m ON s.movie_id = m.id " +
            "ORDER BY o.create_time DESC LIMIT 10")
    java.util.List<Map<String, Object>> getRecentOrders();

    /** 热销电影 Top 10（按已支付/已完成订单数排名） */
    @Select("SELECT m.title AS name, COUNT(o.id) AS sales " +
            "FROM orders o " +
            "JOIN sessions s ON o.session_id = s.id " +
            "JOIN movies m ON s.movie_id = m.id " +
            "WHERE o.status IN ('paid', 'completed') " +
            "GROUP BY m.id, m.title " +
            "ORDER BY sales DESC LIMIT 10")
    java.util.List<Map<String, Object>> getTopMovies();

    /** 月度销售额（当年按月份汇总） */
    @Select("SELECT DATE_FORMAT(o.create_time, '%m月') AS month, " +
            "COALESCE(SUM(o.total_price), 0) AS sales " +
            "FROM orders o " +
            "WHERE o.status IN ('paid', 'completed') " +
            "AND YEAR(o.create_time) = YEAR(CURDATE()) " +
            "GROUP BY DATE_FORMAT(o.create_time, '%Y-%m'), DATE_FORMAT(o.create_time, '%m月') " +
            "ORDER BY DATE_FORMAT(o.create_time, '%Y-%m')")
    java.util.List<Map<String, Object>> getMonthlySales();

    /** 热销产品 Top 8 */
    @Select("SELECT m.title AS name, m.type AS category, m.cover_image AS icon, " +
            "COALESCE(MIN(s.price), 0) AS price, " +
            "COUNT(DISTINCT s.id) AS stock, " +
            "COUNT(DISTINCT o.id) AS sales " +
            "FROM movies m " +
            "LEFT JOIN sessions s ON s.movie_id = m.id " +
            "LEFT JOIN orders o ON o.session_id = s.id AND o.status IN ('paid', 'completed') " +
            "GROUP BY m.id, m.title, m.type, m.cover_image " +
            "ORDER BY sales DESC LIMIT 7")
    java.util.List<Map<String, Object>> getHotProducts();
}