package com.film.order.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单列表DTO（包含关联信息）
 */
@Data
public class OrderListDTO {
    private String id;
    private String orderNumber;
    private Integer userId;
    private Integer sessionId;
    private String seats;
    private BigDecimal totalPrice;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime expireTime;
    private LocalDateTime paymentTime;
    private String transactionId;
    
    // 电影信息
    private String movieTitle;
    
    // 场次信息
    private String startTime;
    private String endTime;
    
    // 影院信息
    private String cinemaName;
    private String cinemaAddress;
    
    // 影厅信息
    private String hallName;
    
    // 用户信息
    private String username;
}
