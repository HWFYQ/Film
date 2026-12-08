package com.film.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 影院实体类
 * 完全按照原始JSP+Servlet项目中的实体类来定义
 */
@Data
@TableName("cinemas")
public class Cinema implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("name")
    private String name;
    
    @TableField("address")
    private String address;
    
    @TableField("phone")
    private String phone;
    
    @TableField("brand")
    private String brand;
    
    @TableField("district")
    private String district;
    
    @TableField("hall_type")
    private String hallType;
    
    @TableField("services")
    private String services;
    
    @TableField("cover_image")
    private String coverImage;
    
    @TableField("show_date_range")
    private String showDateRange;
    
    @TableField("date")
    private String date;
}
