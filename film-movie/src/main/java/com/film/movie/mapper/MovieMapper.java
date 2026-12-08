package com.film.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.film.common.entity.Movie;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 电影Mapper
 */
@Mapper
public interface MovieMapper extends BaseMapper<Movie> {

    /**
     * 查询正在热映的电影
     */
    @Select("SELECT * FROM movies WHERE release_date <= CURDATE() ORDER BY rating DESC LIMIT 8")
    List<Movie> findNowShowingMovies();

    /**
     * 查询即将上映的电影
     */
    @Select("SELECT * FROM movies WHERE release_date > CURDATE() ORDER BY release_date ASC LIMIT 8")
    List<Movie> findUpcomingMovies();

    /**
     * 查询评分最高的电影
     */
    @Select("SELECT * FROM movies ORDER BY rating DESC LIMIT #{limit}")
    List<Movie> findTopRated(@Param("limit") int limit);

    /**
     * 查询今日票房Top
     */
    @Select("SELECT * FROM movies ORDER BY box_office DESC LIMIT #{limit}")
    List<Movie> findTopBoxOfficeToday(@Param("limit") int limit);

    /**
     * 查询最受期待的电影
     */
    @Select("SELECT * FROM movies WHERE release_date > CURDATE() ORDER BY rating DESC LIMIT #{limit}")
    List<Movie> findMostExpected(@Param("limit") int limit);

    /**
     * 多条件筛选查询
     */
    List<Movie> findByCondition(Map<String, Object> params);

    /**
     * 统计符合条件的电影数量
     */
    int countByCondition(Map<String, Object> params);

    /**
     * 搜索电影
     */
    List<Movie> searchMovies(Map<String, Object> params);

    /**
     * 统计搜索结果数量
     */
    int countSearchMovies(Map<String, Object> params);

    /**
     * 查询指定日期上映的电影
     */
    @Select("SELECT * FROM movies WHERE DATE(release_date) = #{date}")
    List<Movie> findMoviesByReleaseDate(@Param("date") String date);

    /**
     * 查询指定月份有电影上映的日期
     */
    @Select("SELECT DISTINCT DAY(release_date) FROM movies WHERE DATE_FORMAT(release_date, '%Y-%m') = #{yearMonth}")
    List<Integer> findDaysWithMovies(@Param("yearMonth") String yearMonth);

    /**
     * 查询相关电影
     */
    @Select("SELECT * FROM movies WHERE type LIKE CONCAT('%', #{type}, '%') AND id != #{movieId} LIMIT #{limit}")
    List<Movie> findRelatedMovies(@Param("movieId") int movieId, @Param("type") String type, @Param("limit") int limit);

    /**
     * 根据评论重新计算电影评分（AVG + COUNT）
     */
    @Update("UPDATE movies SET rating = COALESCE((SELECT AVG(score) FROM comments WHERE movie_id = #{movieId}), 0), " +
            "rating_count = (SELECT COUNT(*) FROM comments WHERE movie_id = #{movieId}) " +
            "WHERE id = #{movieId}")
    void updateRatingByMovieId(@Param("movieId") Integer movieId);
}
