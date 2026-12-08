package com.film.movie.controller;

import com.film.common.entity.Movie;
import com.film.common.result.Result;
import com.film.movie.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 日历控制器
 */
@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
@CrossOrigin
public class CalendarController {

    private final MovieService movieService;

    /**
     * 获取日历数据
     * @param action monthly - 获取月度数据（有电影上映的日期）
     *              daily - 获取指定日期的电影列表
     * @param month 月份（格式：yyyy-MM）
     * @param date 日期（格式：yyyy-MM-dd）
     */
    @GetMapping
    public Result<Map<String, Object>> getCalendar(
            @RequestParam String action,
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String date) {
        
        Map<String, Object> result = new HashMap<>();
        
        if ("monthly".equals(action)) {
            // 获取月度数据
            List<Integer> daysWithMovies = movieService.findDaysWithMovies(month);
            result.put("daysWithMovies", daysWithMovies);
            result.put("movieCounts", new HashMap<>());
            
            // 获取今天日期
            LocalDate today = LocalDate.now();
            result.put("today", today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
        } else if ("daily".equals(action)) {
            // 获取每日数据
            List<Movie> movies = movieService.findMoviesByReleaseDate(date);
            result.put("movies", movies);
        }
        
        return Result.success(result);
    }
}
