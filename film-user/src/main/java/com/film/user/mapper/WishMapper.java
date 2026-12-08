package com.film.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.film.common.entity.Wish;
import com.film.user.vo.WishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 想看Mapper
 */
@Mapper
public interface WishMapper extends BaseMapper<Wish> {

    /**
     * 根据用户ID查询收藏列表（关联电影表，分页）
     */
    @Select("SELECT w.id, w.user_id AS userId, w.movie_id AS movieId, " +
            "m.title, m.cover_image AS coverImage, m.rating, m.type, " +
            "m.duration, m.director, m.actors, " +
            "DATE_FORMAT(w.create_time, '%Y-%m-%d %H:%i:%s') AS createTime " +
            "FROM wishes w " +
            "INNER JOIN movies m ON w.movie_id = m.id " +
            "WHERE w.user_id = #{userId} " +
            "ORDER BY w.create_time DESC " +
            "LIMIT #{offset}, #{pageSize}")
    //@Param给 MyBatis 方法的参数命名（仅一个参数可以省略 ）
    //xml中对应#{id}
    List<WishVO> findWishListByUserId(@Param("userId") Integer userId,
                                      @Param("offset") int offset,
                                      @Param("pageSize") int pageSize);

    /**
     * 统计用户收藏总数
     */
    @Select("SELECT COUNT(*) FROM wishes WHERE user_id = #{userId}")
    long countWishByUserId(@Param("userId") Integer userId);
}
