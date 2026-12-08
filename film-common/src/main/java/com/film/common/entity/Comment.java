package com.film.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 评论实体类
 */
@Data
@TableName("comments")
public class Comment implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("user_id")
    private Integer userId;
    
    @TableField("movie_id")
    private Integer movieId;
    
    @TableField("content")
    private String content;
    
    @TableField("score")
    private Double score;
    
    @TableField("create_time")
    private Date createTime;
    
    @TableField(exist = false)
    private User user;
    
    @TableField(exist = false)
    private Movie movie;
}
