package com.film.movie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.film.common.entity.Movie;

import java.util.List;
import java.util.Map;

/**
 * 电影服务接口
 */
public interface MovieService extends IService<Movie> {

    /**
     * 查询正在热映的电影
     */
    List<Movie> findNowShowingMovies();

    /**
     * 查询即将上映的电影
     */
    List<Movie> findUpcomingMovies();

    /**
     * 查询评分最高的电影
     */
    List<Movie> findTopRated(int limit);

    /**
     * 查询今日票房Top
     */
    List<Movie> findTopBoxOfficeToday(int limit);

    /**
     * 查询最受期待的电影
     */
    List<Movie> findMostExpected(int limit);

    /**
     * 多条件筛选查询
     */
    Map<String, Object> findByCondition(int pageNum, int pageSize, String status, String type, String area, String year, String sort);

    /**
     * 搜索电影
     */
    Map<String, Object> searchMovies(int pageNum, int pageSize, String keyword, String sort);

    /**
     * 查询指定日期上映的电影
     */
    List<Movie> findMoviesByReleaseDate(String date);

    /**
     * 查询指定月份有电影上映的日期
     */
    List<Integer> findDaysWithMovies(String yearMonth);

    /**
     * 查询相关电影
     */
    List<Movie> findRelatedMovies(int movieId, int limit);

    /**
     * 首页数据汇总
     */
    Map<String, Object> getIndexData();
}
