package com.film.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.film.common.entity.Comment;
import com.film.movie.dto.CommentListDTO;
import com.film.movie.mapper.CommentMapper;
import com.film.movie.mapper.MovieMapper;
import com.film.movie.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 评论服务实现类
 */
//标识这是一个 Service 层组件，会被 Spring 自动扫描并注册为 Bean
@Service
//自动生成包含所有 final 字段的构造器
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final CommentMapper commentMapper;
    private final MovieMapper movieMapper;

    /**
     * 根据电影ID查询评论列表（按创建时间倒序）
     *
     * @param movieId 电影ID
     * @return 评论列表，按最新时间排序
     */
    @Override
    public List<Comment> findByMovieId(Integer movieId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getMovieId, movieId)
                .orderByDesc(Comment::getCreateTime);
        return commentMapper.selectList(wrapper);
    }

    /**
     * 添加评论并更新电影评分
     * 使用事务保证数据一致性：评论插入成功后自动重新计算电影平均分
     *
     * @param comment 评论对象（包含movieId、userId、content、score等字段）
     * @return 是否添加成功
     */
    @Override
    @Transactional
    public boolean addComment(Comment comment) {
        comment.setCreateTime(new Date());
        boolean result = commentMapper.insert(comment) > 0;
        if (result) {
            movieMapper.updateRatingByMovieId(comment.getMovieId());
        }
        return result;
    }

    @Override
    @Transactional
    public boolean deleteComment(Integer commentId, Integer userId) {
        // 先查评论获取movieId，再删除，最后更新评分
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || !comment.getUserId().equals(userId)) {
            return false;
        }
        // 步骤3：构建删除条件（双重验证：ID + 用户ID）
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getId, commentId)
                .eq(Comment::getUserId, userId);
        // 步骤4：执行删除操作
        boolean result = commentMapper.delete(wrapper) > 0;
        // 步骤5：删除成功后重新计算电影评分
        if (result) {
            movieMapper.updateRatingByMovieId(comment.getMovieId());
        }
        return result;
    }

    @Override
    public void findAllCommentList(Page<CommentListDTO> page, String username, String movieTitle) {
        long total = commentMapper.countAllCommentListWithSearch(username, movieTitle);
        page.setTotal(total);
        
        int offset = (int) ((page.getCurrent() - 1) * page.getSize());
        List<CommentListDTO> records = commentMapper.findAllCommentListWithSearch(offset, (int) page.getSize(), username, movieTitle);
        page.setRecords(records);
    }

    @Override
    public CommentListDTO findCommentDetailById(Integer id) {
        return commentMapper.findCommentDetailById(id);
    }


    /**
     * 管理员删除评论（不验证用户权限）并更新电影评分
     *
     * @param id 评论ID
     */
    @Override
    @Transactional
    public void deleteCommentById(Integer id) {
        // 步骤1：查询评论获取movieId（用于后续更新评分）
        Comment comment = commentMapper.selectById(id);

        // 步骤2：如果评论存在，执行删除并更新评分
        if (comment != null) {
            // 删除评论记录
            commentMapper.deleteCommentById(id);

            // 重新计算电影平均评分
            movieMapper.updateRatingByMovieId(comment.getMovieId());
        }
    }
}