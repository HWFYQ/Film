package com.film.movie.dto;

import lombok.Data;

import java.util.Date;

/**
 * 评论列表DTO（用于管理员）
 * 评论列表的数据传输对象（DTO）
 * 关联表
 */
@Data
public class CommentListDTO {
    private Integer id;
    private Integer userId;
    private Integer movieId;
    private String content;
    private Double score;
    private Date createTime;
    private String username;
    private String movieTitle;
}
