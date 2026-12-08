package com.film.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.film.common.entity.Comment;
import com.film.movie.dto.CommentListDTO;

/**
 * 评论服务接口
 */
public interface CommentService extends IService<Comment> {

    /**
     * 根据电影ID查询评论列表
     */
    java.util.List<Comment> findByMovieId(Integer movieId);

    /**
     * 添加评论
     */
    boolean addComment(Comment comment);

    /**
     * 删除评论
     */
    boolean deleteComment(Integer commentId, Integer userId);

    /**
     * 分页查询所有评论（用于管理员）
     */
    void findAllCommentList(Page<CommentListDTO> page, String username, String movieTitle);

    /**
     * 根据ID查询评论详情（用于管理员）
     */
    CommentListDTO findCommentDetailById(Integer id);

    /**
     * 删除评论（用于管理员）
     */
    void deleteCommentById(Integer id);
}
