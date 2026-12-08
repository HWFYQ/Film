package com.film.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 */
@Data
@TableName("orders")
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.INPUT)
    private String id;

    @TableField("user_id")
    private Integer userId;

    @TableField("session_id")
    private Integer sessionId;

    private String seats;

    @TableField("total_price")
    private BigDecimal totalPrice;

    private String status;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("order_no")
    private String orderNumber;

    @TableField("expire_time")
    private LocalDateTime expireTime;

    @TableField("pay_time")
    private LocalDateTime paymentTime;

    @TableField("pay_type")
    private String transactionId;
}
