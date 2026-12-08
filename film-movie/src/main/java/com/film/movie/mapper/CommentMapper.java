package com.film.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.film.common.entity.Comment;
import com.film.movie.dto.CommentListDTO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 评论Mapper
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    /**
     * 分页查询所有评论（用于管理员）
     */
    @Select("SELECT c.id, c.user_id as userId, c.movie_id as movieId, c.content, c.score, c.create_time as createTime, " +
            "u.username, " +
            "m.title as movieTitle " +
            "FROM comments c " +
            "LEFT JOIN users u ON c.user_id = u.id " +
            "LEFT JOIN movies m ON c.movie_id = m.id " +
            "ORDER BY c.create_time DESC LIMIT #{offset}, #{size}")
    List<CommentListDTO> findAllCommentList(@Param("offset") int offset, @Param("size") int size);

    /**
     * 分页查询评论（带搜索条件）
     */
    @Select("<script>SELECT c.id, c.user_id as userId, c.movie_id as movieId, c.content, c.score, c.create_time as createTime, " +
            "u.username, " +
            "m.title as movieTitle " +
            "FROM comments c " +
            "LEFT JOIN users u ON c.user_id = u.id " +
            "LEFT JOIN movies m ON c.movie_id = m.id " +
            "WHERE 1=1 " +
            "<if test='username != null and username != \"\"'>AND u.username LIKE CONCAT('%', #{username}, '%')</if> " +
            "<if test='movieTitle != null and movieTitle != \"\"'>AND m.title LIKE CONCAT('%', #{movieTitle}, '%')</if> " +
            "ORDER BY c.create_time DESC LIMIT #{offset}, #{size}</script>")
    List<CommentListDTO> findAllCommentListWithSearch(@Param("offset") int offset, @Param("size") int size,
                                                       @Param("username") String username,
                                                       @Param("movieTitle") String movieTitle);

    /**
     * 统计所有评论数量（用于管理员）
     */
    @Select("SELECT COUNT(*) FROM comments")
    long countAllCommentList();

    /**
     * 统计评论数量（带搜索条件）
     */
    @Select("<script>SELECT COUNT(*) FROM comments c " +
            "LEFT JOIN users u ON c.user_id = u.id " +
            "LEFT JOIN movies m ON c.movie_id = m.id " +
            "WHERE 1=1 " +
            "<if test='username != null and username != \"\"'>AND u.username LIKE CONCAT('%', #{username}, '%')</if> " +
            "<if test='movieTitle != null and movieTitle != \"\"'>AND m.title LIKE CONCAT('%', #{movieTitle}, '%')</if></script>")
    long countAllCommentListWithSearch(@Param("username") String username,
                                        @Param("movieTitle") String movieTitle);

    /**
     * 根据ID查询评论详情（用于管理员）
     */
    @Select("SELECT c.id, c.user_id as userId, c.movie_id as movieId, c.content, c.score, c.create_time as createTime, " +
            "u.username, " +
            "m.title as movieTitle " +
            "FROM comments c " +
            "LEFT JOIN users u ON c.user_id = u.id " +
            "LEFT JOIN movies m ON c.movie_id = m.id " +
            "WHERE c.id = #{id}")
    CommentListDTO findCommentDetailById(@Param("id") Integer id);

    /**
     * 删除评论（用于管理员）
     */
    @Delete("DELETE FROM comments WHERE id = #{id}")
    void deleteCommentById(@Param("id") Integer id);
}
