package com.film.cinema.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.film.common.entity.Movie;
import com.film.common.entity.Session;

import java.util.List;

/**
 * 场次服务接口
 */
public interface SessionService extends IService<Session> {

    /**
     * 根据影院ID和日期查询有排片的电影
     */
    List<Movie> findMoviesWithSessionsByCinemaAndDate(int cinemaId, String date);

    /**
     * 根据影院ID、电影ID、日期查询场次
     */
    List<Session> findSessionsByCinemaMovieDate(int cinemaId, int movieId, String date);

    /**
     * 根据电影ID和影院ID查询场次
     */
    List<Session> findByMovieAndCinema(int movieId, int cinemaId);

    /**
     * 根据ID查询场次详情
     */
    Session findById(int id);

    /**
     * 查询影院有排片的日期
     */
    List<String> findShowDatesByCinema(int cinemaId);

    /**
     * 查询影院指定电影有排片的日期
     */
    List<String> findShowDatesByCinemaAndMovie(int cinemaId, int movieId);

    /**
     * 更新座位状态
     */
    boolean updateSeatStatus(int sessionId, String seats, String action);
}
