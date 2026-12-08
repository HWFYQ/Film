package com.film.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
@TableName("users")
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("username")
    private String username;
    
    @TableField("password")
    private String password;
    
    @TableField("role")
    private String role;
    
    @TableField("email")
    private String email;
    
    @TableField("phone")
    private String phone;
    
    @TableField("avatar")
    private String avatar;
    
    @TableField("create_time")
    private LocalDateTime createTime;
    
    @TableField(exist = false)
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private LocalDateTime registrationDate;
    
    @TableField(exist = false)
    private Integer userStatus;
    
    @TableField(exist = false)
    private String nickname;
    
    @TableField(exist = false)
    private String city;
    
    @TableField(exist = false)
    private String memberType;
    
    @TableField(exist = false)
    private String personalizedSignature;
    
    @TableField(exist = false)
    private String phoneMasked;
}
