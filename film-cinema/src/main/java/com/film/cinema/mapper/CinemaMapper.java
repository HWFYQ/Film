package com.film.cinema.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.film.common.entity.Cinema;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 影院Mapper
 */
@Mapper
public interface CinemaMapper extends BaseMapper<Cinema> {

    /**
     * 查询所有影院
     */
    @Select("SELECT * FROM cinemas ORDER BY id DESC")
    List<Cinema> findAll();

    /**
     * 根据影院ID查询完整信息
     */
    @Select("SELECT * FROM cinemas WHERE id = #{id}")
    Cinema findById(@Param("id") int id);

    /**
     * 查询相关影院（同一行政区）
     */
    @Select("SELECT * FROM cinemas WHERE district = (SELECT district FROM cinemas WHERE id = #{currentCinemaId}) AND id != #{currentCinemaId} LIMIT #{limit}")
    List<Cinema> findRelatedCinemas(@Param("currentCinemaId") int currentCinemaId, @Param("limit") int limit);

    /**
     * 多条件筛选影院
     */
    @Select("<script>" +
            "SELECT * FROM cinemas" +
            "<if test='brand != null and brand != \"\" and brand != \"全部\"'> WHERE brand = #{brand}</if>" +
            "<if test='brand == null or brand == \"\" or brand == \"全部\"'>" +
            "<if test='district != null and district != \"\" and district != \"全部\"'> WHERE district = #{district}</if>" +
            "</if>" +
            "<if test='brand != null and brand != \"\" and brand != \"全部\"'>" +
            "<if test='district != null and district != \"\" and district != \"全部\"'> AND district = #{district}</if>" +
            "</if>" +
            "<if test='hallType != null and hallType != \"\" and hallType != \"全部\"'> AND hall_type LIKE CONCAT('%', #{hallType}, '%')</if>" +
            "<if test='services != null and services != \"\" and services != \"全部\"'> AND services LIKE CONCAT('%', #{services}, '%')</if>" +
            " ORDER BY id DESC" +
            "</script>")
    List<Cinema> findByCondition(@Param("brand") String brand, 
                                  @Param("district") String district, 
                                  @Param("hallType") String hallType, 
                                  @Param("services") String services);

    /**
     * 查询有指定电影排片的影院（支持日期筛选）
     */
    @Select("<script>" +
            "SELECT DISTINCT c.* FROM cinemas c " +
            "INNER JOIN halls h ON c.id = h.cinema_id " +
            "INNER JOIN sessions s ON h.id = s.hall_id " +
            "WHERE s.movie_id = #{movieId} " +
            "<if test='date != null and date != \"\"'>AND DATE(s.start_time) = #{date}</if>" +
            "<if test='brand != null and brand != \"\" and brand != \"全部\"'>AND c.brand = #{brand}</if>" +
            "<if test='district != null and district != \"\" and district != \"全部\"'>AND c.district = #{district}</if>" +
            "<if test='hallType != null and hallType != \"\" and hallType != \"全部\"'>AND c.hall_type LIKE CONCAT('%', #{hallType}, '%')</if>" +
            "<if test='services != null and services != \"\" and services != \"全部\"'>AND c.services LIKE CONCAT('%', #{services}, '%')</if>" +
            " ORDER BY c.id DESC" +
            "</script>")
    List<Cinema> findCinemasWithMovieSessions(
            @Param("movieId") Integer movieId,
            @Param("date") String date,
            @Param("brand") String brand,
            @Param("district") String district,
            @Param("hallType") String hallType,
            @Param("services") String services);

    /**
     * 查询有指定电影排片的影院总数（用于分页）
     */
    @Select("<script>" +
            "SELECT COUNT(DISTINCT c.id) FROM cinemas c " +
            "INNER JOIN halls h ON c.id = h.cinema_id " +
            "INNER JOIN sessions s ON h.id = s.hall_id " +
            "WHERE s.movie_id = #{movieId} " +
            "<if test='date != null and date != \"\"'>AND DATE(s.start_time) = #{date}</if>" +
            "<if test='brand != null and brand != \"\" and brand != \"全部\"'>AND c.brand = #{brand}</if>" +
            "<if test='district != null and district != \"\" and district != \"全部\"'>AND c.district = #{district}</if>" +
            "<if test='hallType != null and hallType != \"\" and hallType != \"全部\"'>AND c.hall_type LIKE CONCAT('%', #{hallType}, '%')</if>" +
            "<if test='services != null and services != \"\" and services != \"全部\"'>AND c.services LIKE CONCAT('%', #{services}, '%')</if>" +
            "</script>")
    int countCinemasWithMovieSessions(
            @Param("movieId") Integer movieId,
            @Param("date") String date,
            @Param("brand") String brand,
            @Param("district") String district,
            @Param("hallType") String hallType,
            @Param("services") String services);
}
