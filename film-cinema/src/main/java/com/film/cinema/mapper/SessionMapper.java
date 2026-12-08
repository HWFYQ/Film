package com.film.cinema.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.film.cinema.dto.SessionListDTO;
import com.film.common.entity.Session;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 场次Mapper
 * sessions表通过hall_id关联halls表，halls表有cinema_id
 */
@Mapper
public interface SessionMapper extends BaseMapper<Session> {

    /**
     * 根据影院ID和日期查询有排片的电影
     * sessions -> halls -> cinemas
     */
    @Select("SELECT DISTINCT m.* FROM movies m " +
            "INNER JOIN sessions s ON m.id = s.movie_id " +
            "INNER JOIN halls h ON s.hall_id = h.id " +
            "WHERE h.cinema_id = #{cinemaId} " +
            "AND DATE(s.start_time) = #{date}")
    List<com.film.common.entity.Movie> findMoviesWithSessionsByCinemaAndDate(
            @Param("cinemaId") int cinemaId,
            @Param("date") String date);

    /**
     * 根据影院ID、电影ID、日期查询场次（关联halls表获取影厅名称）
     */
    @Select("SELECT s.id, s.hall_id, s.movie_id, s.start_time, s.end_time, s.price, s.lang, h.name AS hallName FROM sessions s " +
            "INNER JOIN halls h ON s.hall_id = h.id " +
            "WHERE h.cinema_id = #{cinemaId} AND s.movie_id = #{movieId} AND DATE(s.start_time) = #{date}")
    List<Session> findSessionsByCinemaMovieDate(
            @Param("cinemaId") int cinemaId,
            @Param("movieId") int movieId,
            @Param("date") String date);

    /**
     * 根据电影ID和影院ID查询场次
     */
    @Select("SELECT s.id, s.hall_id, s.movie_id, s.start_time, s.end_time, s.price, s.lang, h.name AS hallName FROM sessions s " +
            "INNER JOIN halls h ON s.hall_id = h.id " +
            "WHERE s.movie_id = #{movieId} AND h.cinema_id = #{cinemaId}")
    List<Session> findByMovieAndCinema(@Param("movieId") int movieId, @Param("cinemaId") int cinemaId);

    /**
     * 根据ID查询场次详情（关联影厅信息）
     */
    @Select("SELECT s.id, s.hall_id, s.movie_id, s.start_time, s.end_time, s.price, s.lang, " +
            "h.id AS hall_id, h.name AS hall_name, h.cinema_id AS hall_cinema_id, " +
            "h.seat_rows AS hall_seat_rows, h.seat_cols AS hall_seat_cols " +
            "FROM sessions s " +
            "LEFT JOIN halls h ON s.hall_id = h.id " +
            "WHERE s.id = #{id}")
    Session findById(@Param("id") int id);

    /**
     * 查询影院有排片的日期
     */
    @Select("SELECT DISTINCT DATE(s.start_time) FROM sessions s " +
            "INNER JOIN halls h ON s.hall_id = h.id " +
            "WHERE h.cinema_id = #{cinemaId}")
    List<String> findShowDatesByCinema(@Param("cinemaId") int cinemaId);

    /**
     * 查询影院指定电影有排片的日期
     */
    @Select("SELECT DISTINCT DATE(s.start_time) FROM sessions s " +
            "INNER JOIN halls h ON s.hall_id = h.id " +
            "WHERE h.cinema_id = #{cinemaId} AND s.movie_id = #{movieId}")
    List<String> findShowDatesByCinemaAndMovie(@Param("cinemaId") int cinemaId, @Param("movieId") int movieId);

    /**
     * 分页查询所有场次（用于管理员，关联电影、影厅和影院信息）
     */
    @Select("SELECT s.id, s.hall_id as hallId, s.movie_id as movieId, s.start_time as startTime, s.end_time as endTime, s.price, s.lang, " +
            "h.name AS hallName, m.title AS movieTitle, c.name AS cinemaName " +
            "FROM sessions s " +
            "LEFT JOIN halls h ON s.hall_id = h.id " +
            "LEFT JOIN cinemas c ON h.cinema_id = c.id " +
            "LEFT JOIN movies m ON s.movie_id = m.id " +
            "ORDER BY s.start_time DESC LIMIT #{offset}, #{size}")
    List<SessionListDTO> findAllSessionList(@Param("offset") int offset, @Param("size") int size);

    /**
     * 分页查询场次（带搜索条件）
     */
    @Select("<script>SELECT s.id, s.hall_id as hallId, s.movie_id as movieId, s.start_time as startTime, s.end_time as endTime, s.price, s.lang, " +
            "h.name AS hallName, m.title AS movieTitle, c.name AS cinemaName " +
            "FROM sessions s " +
            "LEFT JOIN halls h ON s.hall_id = h.id " +
            "LEFT JOIN cinemas c ON h.cinema_id = c.id " +
            "LEFT JOIN movies m ON s.movie_id = m.id " +
            "WHERE 1=1 " +
            "<if test='movieTitle != null and movieTitle != \"\"'>AND m.title LIKE CONCAT('%', #{movieTitle}, '%')</if> " +
            "<if test='cinemaName != null and cinemaName != \"\"'>AND c.name LIKE CONCAT('%', #{cinemaName}, '%')</if> " +
            "ORDER BY s.start_time DESC LIMIT #{offset}, #{size}</script>")
    List<SessionListDTO> findAllSessionListWithSearch(@Param("offset") int offset, @Param("size") int size,
                                                      @Param("movieTitle") String movieTitle,
                                                      @Param("cinemaName") String cinemaName);

    /**
     * 统计所有场次数量（用于管理员）
     */
    @Select("SELECT COUNT(*) FROM sessions")
    long countAllSessionList();

    /**
     * 统计场次数量（带搜索条件）
     */
    @Select("<script>SELECT COUNT(*) FROM sessions s " +
            "LEFT JOIN halls h ON s.hall_id = h.id " +
            "LEFT JOIN cinemas c ON h.cinema_id = c.id " +
            "LEFT JOIN movies m ON s.movie_id = m.id " +
            "WHERE 1=1 " +
            "<if test='movieTitle != null and movieTitle != \"\"'>AND m.title LIKE CONCAT('%', #{movieTitle}, '%')</if> " +
            "<if test='cinemaName != null and cinemaName != \"\"'>AND c.name LIKE CONCAT('%', #{cinemaName}, '%')</if></script>")
    long countAllSessionListWithSearch(@Param("movieTitle") String movieTitle,
                                        @Param("cinemaName") String cinemaName);
}
