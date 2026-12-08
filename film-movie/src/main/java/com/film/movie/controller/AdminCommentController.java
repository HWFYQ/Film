package com.film.movie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.film.common.entity.Comment;
import com.film.common.result.Result;
import com.film.movie.dto.CommentListDTO;
import com.film.movie.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员评论管理控制器
 */
@RestController
@RequestMapping("/admin/comment")
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentService commentService;

    /**
     * 获取评论列表（分页 + 多条件组合模糊查询）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getCommentList(
            @RequestParam(defaultValue = "1") int p,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String movieTitle) {
        Map<String, Object> result = new HashMap<>();
        
        Page<CommentListDTO> page = new Page<>(p, size);
        commentService.findAllCommentList(page, username, movieTitle);
        
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        result.put("page", p);
        result.put("totalPages", page.getPages());
        
        return Result.success(result);
    }

    /**
     * 获取评论详情
     */
    @GetMapping("/detail")
    public Result<CommentListDTO> getCommentDetail(@RequestParam Integer id) {
        CommentListDTO commentDetail = commentService.findCommentDetailById(id);
        if (commentDetail != null) {
            return Result.success(commentDetail);
        }
        return Result.error(404, "评论不存在");
    }

    /**
     * 删除评论
     */
    @GetMapping("/delete")
    public Result<String> deleteComment(@RequestParam Integer id) {
        commentService.deleteCommentById(id);
        return Result.success("删除成功");
    }

    /**
     * 添加评论（管理员后台添加）
     */
    @PostMapping("/add")
    public Result<String> addComment(@RequestBody Comment comment) {
        if (comment.getUserId() == null || comment.getMovieId() == null) {
            return Result.error("用户ID和电影ID不能为空");
        }
        if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            return Result.error("评论内容不能为空");
        }
        if (comment.getScore() == null) {
            return Result.error("评分不能为空");
        }
        boolean success = commentService.addComment(comment);
        if (success) {
            return Result.success("添加成功");
        }
        return Result.error("添加失败");
    }
}
