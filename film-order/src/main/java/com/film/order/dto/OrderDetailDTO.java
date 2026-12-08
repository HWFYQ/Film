package com.film.order.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单详情DTO
 */
@Data
public class OrderDetailDTO {
    private String orderNumber;
    private String seats;
    private BigDecimal totalPrice;
    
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
}
