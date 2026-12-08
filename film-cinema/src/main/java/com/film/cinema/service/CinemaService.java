package com.film.cinema.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.film.common.entity.Cinema;

import java.util.List;

/**
 * 影院服务接口
 */
public interface CinemaService extends IService<Cinema> {

    /**
     * 查询所有影院
     */
    List<Cinema> findAllCinemas();

    /**
     * 根据ID查询影院
     */
    Cinema findById(int id);

    /**
     * 查询相关影院
     */
    List<Cinema> findRelatedCinemas(int cinemaId, int limit);

    /**
     * 多条件筛选影院
     */
    List<Cinema> findByCondition(String brand, String district, String hallType, String services);

    /**
     * 查询有指定电影排片的影院（支持分页和筛选）
     */
    List<Cinema> findCinemasWithMovieSessions(Integer movieId, String date, String brand, String district, String hallType, String services);

    /**
     * 查询有指定电影排片的影院总数
     */
    int countCinemasWithMovieSessions(Integer movieId, String date, String brand, String district, String hallType, String services);
}
