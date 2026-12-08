package com.film.cinema.controller;

import com.film.cinema.service.SessionService;
import com.film.common.entity.Session;
import com.film.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 场次控制器
 */
@RestController
@RequestMapping("/api/session")
@RequiredArgsConstructor
@CrossOrigin
public class SessionController {

    private final SessionService sessionService;

    /**
     * 场次详情
     */
    @GetMapping("/detail/{id}")
    public Result<Session> getSessionDetail(@PathVariable Integer id) {
        Session session = sessionService.findById(id);
        if (session == null) {
            return Result.notFound();
        }
        return Result.success(session);
    }

    /**
     * 查询场次列表
     */
    @GetMapping("/list")
    public Result<List<Session>> getSessionList(
            @RequestParam Integer movieId,
            @RequestParam Integer cinemaId) {

        List<Session> sessions = sessionService.findByMovieAndCinema(movieId, cinemaId);
        return Result.success(sessions);
    }

    /**
     * 更新座位状态
     */
    @PostMapping("/seat/update")
    public Result<String> updateSeatStatus(@RequestBody Map<String, Object> params) {
        Integer sessionId = (Integer) params.get("sessionId");
        String seats = (String) params.get("seats");
        String action = (String) params.get("action");

        boolean success = sessionService.updateSeatStatus(sessionId, seats, action);
        if (success) {
            return Result.success("座位状态更新成功");
        }
        return Result.error("座位状态更新失败");
    }


    /**
     * 获取可选日期
     */
    @GetMapping("/dates/{cinemaId}")
    public Result<List<String>> getShowDates(@PathVariable Integer cinemaId) {
        List<String> dates = sessionService.findShowDatesByCinema(cinemaId);
        return Result.success(dates);
    }

    /**
     * 获取电影可选日期（支持查询参数方式）
     */
    @GetMapping("/dates")
    public Result<List<String>> getShowDatesByMovie(
            @RequestParam Integer cinemaId,
            @RequestParam Integer movieId) {

        List<String> dates = sessionService.findShowDatesByCinemaAndMovie(cinemaId, movieId);
        return Result.success(dates);
    }

    /**
     * 获取电影可选日期（路径参数方式）
     */
    @GetMapping("/dates/{cinemaId}/{movieId}")
    public Result<List<String>> getShowDatesByMoviePath(
            @PathVariable Integer cinemaId,
            @PathVariable Integer movieId) {

        List<String> dates = sessionService.findShowDatesByCinemaAndMovie(cinemaId, movieId);
        return Result.success(dates);
    }
}
