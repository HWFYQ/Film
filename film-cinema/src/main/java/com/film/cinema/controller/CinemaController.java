package com.film.cinema.controller;

import com.film.cinema.service.CinemaService;
import com.film.cinema.service.SessionService;
import com.film.common.entity.Cinema;
import com.film.common.entity.Movie;
import com.film.common.entity.Session;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.film.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 影院控制器
 */
@RestController
@RequestMapping("/api/cinema")
@RequiredArgsConstructor
@CrossOrigin
public class CinemaController {

    private final CinemaService cinemaService;
    private final SessionService sessionService;

    /**
     * 获取所有影院列表（支持分页和筛选）
     * 如果传入 movieId，则只返回有该电影排片的影院
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getCinemaList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer movieId,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String hallType,
            @RequestParam(required = false) String services) {
        
        Map<String, Object> data = new HashMap<>();
        
        // 如果传入了 movieId，只查询有该电影排片的影院
        if (movieId != null && movieId > 0) {
            // 先获取总数用于分页
            int total = cinemaService.countCinemasWithMovieSessions(movieId, date, brand, district, hallType, services);
            data.put("total", total);
            
            // 计算分页
            int totalPages = (int) Math.ceil((double) total / pageSize);
            int offset = (pageNum - 1) * pageSize;
            
            // 查询当前页的数据（手动分页）
            List<Cinema> cinemas = cinemaService.findCinemasWithMovieSessions(movieId, date, brand, district, hallType, services);
            
            // 手动分页处理
            int fromIndex = Math.min(offset, cinemas.size());
            int toIndex = Math.min(offset + pageSize, cinemas.size());
            List<Cinema> pageData = cinemas.subList(fromIndex, toIndex);
            
            data.put("list", pageData);
        } else {
            // 原有的查询逻辑：查询所有影院
            Page<Cinema> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<Cinema> wrapper = new LambdaQueryWrapper<>();
            
            // 品牌筛选
            if (brand != null && !"全部".equals(brand)) {
                wrapper.eq(Cinema::getBrand, brand);
            }
            
            // 行政区筛选
            if (district != null && !"全部".equals(district)) {
                wrapper.eq(Cinema::getDistrict, district);
            }
            
            // 影厅类型筛选
            if (hallType != null && !"全部".equals(hallType)) {
                wrapper.like(Cinema::getHallType, hallType);
            }
            
            // 服务筛选
            if (services != null && !"全部".equals(services)) {
                wrapper.like(Cinema::getServices, services);
            }
            
            IPage<Cinema> cinemaPage = cinemaService.page(page, wrapper);
            
            data.put("list", cinemaPage.getRecords());
            data.put("total", cinemaPage.getTotal());
        }
        
        return Result.success(data);
    }

    /**
     * 影院详情
     */
    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getCinemaDetail(@PathVariable Integer id) {
        Cinema cinema = cinemaService.findById(id);
        if (cinema == null) {
            return Result.notFound();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("cinema", cinema);

        // 相关影院
        data.put("relatedCinemas", cinemaService.findRelatedCinemas(id, 6));

        return Result.success(data);
    }

    /**
     * 选择影院页面（查看某电影的可选影院）
     */
    @GetMapping("/select")
    public Result<Map<String, Object>> selectCinema(
            @RequestParam(required = false) Integer movieId) {

        List<Cinema> cinemas = cinemaService.findAllCinemas();

        Map<String, Object> data = new HashMap<>();
        data.put("cinemas", cinemas);

        return Result.success(data);
    }

    /**
     * 场次列表页面
     */
    @GetMapping("/session/list")
    public Result<Map<String, Object>> getSessionList(
            @RequestParam Integer cinemaId,
            @RequestParam(required = false) Integer movieId,
            @RequestParam(required = false) String date) {

        //查询影院基本信息
        Cinema cinema = cinemaService.findById(cinemaId);
        if (cinema == null) {
            return Result.notFound();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("cinema", cinema);

        // 查询当天有排片的电影
        if (date == null || date.isEmpty()) {
            date = java.time.LocalDate.now().toString();
        }
        ///查询该影院当天有排片的所有电影
        List<Movie> movies = sessionService.findMoviesWithSessionsByCinemaAndDate(cinemaId, date);
        data.put("movies", movies);

        // 如果指定了电影，查询场次
        if (movieId != null && movieId > 0) {
            List<Session> sessions = sessionService.findSessionsByCinemaMovieDate(cinemaId, movieId, date);
            data.put("sessions", sessions);
        }

        // 可选日期
        List<String> showDates = sessionService.findShowDatesByCinema(cinemaId);
        data.put("showDates", showDates);

        // 相关影院
        data.put("relatedCinemas", cinemaService.findRelatedCinemas(cinemaId, 6));

        return Result.success(data);
    }

    /**
     * 影厅列表（获取影厅座位布局（行数、列数））
     */
    @GetMapping("/hall/list/{cinemaId}")
    public Result<List<com.film.common.entity.Hall>> getHallList(@PathVariable Integer cinemaId) {
        return Result.success(null); // 需要HallService
    }

    /**
     * 多条件筛选影院
     */
    @GetMapping("/filter")
    public Result<List<Cinema>> filterCinemas(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String hallType,
            @RequestParam(required = false) String services) {

        List<Cinema> cinemas = cinemaService.findByCondition(brand, district, hallType, services);
        return Result.success(cinemas);
    }
}
