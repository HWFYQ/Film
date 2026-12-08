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
 * 场次实体类
 */
@Data
@TableName("sessions")
public class Session implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer hallId;
    private Integer movieId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal price;
    @TableField(exist = false)
    private Integer availableSeats;
    @TableField(exist = false)
    private Integer totalSeats;
    @TableField(exist = false)
    private String seatStatus;
    private String lang;
    @TableField(exist = false)
    private String hallName;
    @TableField(exist = false)
    private Hall hall;
    @TableField(exist = false)
    private LocalDateTime createTime;
    @TableField(exist = false)
    private LocalDateTime updateTime;

    public Hall getHall() {
        return hall;
    }

    public void setHall(Hall hall) {
        this.hall = hall;
    }
}
