package com.film.movie.controller;

import com.film.common.entity.Comment;
import com.film.common.result.Result;
import com.film.common.util.JwtUtil;
import com.film.movie.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 评论控制器
 */
@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
@CrossOrigin
public class CommentController {

    private final CommentService commentService;
    private final JwtUtil jwtUtil;

    /**
     * 添加评论
     */
    @PostMapping("/add")
    public Result<String> addComment(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody Comment comment) {
        System.out.println("DEBUG: raw token = " + token);
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        System.out.println("DEBUG: processed token = " + token);

        if (token == null) {
            return Result.unauthorized();
        }

        try {
            boolean valid = jwtUtil.validateToken(token);
            System.out.println("DEBUG: validateToken = " + valid);
            if (valid) {
                Integer userId = jwtUtil.getUserIdFromToken(token);
                System.out.println("DEBUG: userId = " + userId);
                comment.setUserId(userId);
                boolean success = commentService.addComment(comment);
                System.out.println("DEBUG: addComment success = " + success);
                if (success) {
                    return Result.success("评论成功");
                }
                return Result.error("评论保存失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteComment(
            @PathVariable Integer id,
            @RequestHeader(value = "Authorization", required = false) String token) {

        if (token == null) {
            return Result.unauthorized();
        }

        try {
            if (jwtUtil.validateToken(token)) {
                Integer userId = jwtUtil.getUserIdFromToken(token);
                boolean success = commentService.deleteComment(id, userId);
                if (success) {
                    return Result.success("删除成功");
                }
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error(400, e.getMessage());
        }

        return Result.unauthorized();
    }

    /**
     * 获取电影评论列表
     */
    @GetMapping("/movie/{movieId}")
    public Result<java.util.List<Comment>> getComments(@PathVariable Integer movieId) {
        return Result.success(commentService.findByMovieId(movieId));
    }
}
