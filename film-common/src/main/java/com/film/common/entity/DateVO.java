package com.film.common.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 日历日期数据封装VO
 */
@Data
public class DateVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String date;
    private List<Integer> movieIds;
    private Integer count;

    public DateVO() {
    }

    public DateVO(String date, List<Integer> movieIds) {
        this.date = date;
        this.movieIds = movieIds;
        this.count = movieIds != null ? movieIds.size() : 0;
    }
}
