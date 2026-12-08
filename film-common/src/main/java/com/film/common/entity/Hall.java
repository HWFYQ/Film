package com.film.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 影厅实体类
 */
@Data
@TableName("halls")
public class Hall implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer cinemaId;
    private String name;
    @TableField(exist = false)
    private Integer totalSeats;
    @TableField(exist = false)
    private String hallType;
    @TableField(exist = false)
    private String seatLayout;
    private Integer seatRows;
    private Integer seatCols;
    @TableField(exist = false)
    private LocalDateTime createTime;
    @TableField(exist = false)
    private LocalDateTime updateTime;
}
