package com.film.user.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 收藏列表视图对象
 * 据库中的 wish 表和 movie 表的数据组合成一个完整的展示对象
 */
@Data
public class WishVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private Integer userId;
    private Integer movieId;
    private String title;
    private String coverImage;
    private Double rating;
    private String type;
    private Integer duration;
    private String director;
    private String actors;
    private String createTime;
}
