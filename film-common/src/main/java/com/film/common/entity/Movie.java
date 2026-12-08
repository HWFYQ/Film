package com.film.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Date;

/**
 * 电影实体类
 * 完全按照原始JSP+Servlet项目中的实体类来定义
 */
@Data
@TableName("movies")
public class Movie implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("title")
    private String title;
    
    @TableField("english_title")
    private String englishTitle;
    
    @TableField("rating")
    private Double rating;
    
    @TableField("rating_count")
    private Integer ratingCount;
    
    @TableField("director")
    private String director;
    
    @TableField("actors")
    private String actors;
    
    @TableField("duration")
    private Integer duration;
    
    @TableField("type")
    private String type;
    
    @TableField("area")
    private String area;
    
    @TableField("release_date")
    private Date releaseDate;
    
    @TableField("description")
    private String description;
    
    @TableField("cover_image")
    private String coverImage;
    
    @TableField("box_office")
    private Double boxOffice;
    
    @TableField("isnowshowing")
    private Integer isNowShowing;
    
    @TableField("isupcoming")
    private Integer isUpcoming;
    
    @TableField("want_to_watch")
    private Integer wantToWatch;
    
    @TableField("want_update_time")
    private Timestamp wantUpdateTime;
    
    @TableField("status")
    private Integer status;
}