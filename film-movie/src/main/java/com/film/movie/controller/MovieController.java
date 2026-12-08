package com.film.movie.controller;

import com.film.common.entity.CastMember;
import com.film.common.entity.Movie;
import com.film.common.result.Result;
import com.film.common.util.JwtUtil;
import com.film.movie.service.CommentService;
import com.film.movie.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.*;

/**
 * 电影控制器
 */
@RestController
@RequestMapping("/api/movie")
@RequiredArgsConstructor
@CrossOrigin
public class MovieController {

    private final MovieService movieService;
    private final CommentService commentService;
    private final JwtUtil jwtUtil;
    private final RestTemplate restTemplate;

    /**
     * 首页数据
     */
    @GetMapping("/index")
    public Result<Map<String, Object>> getIndexData() {
        Map<String, Object> data = movieService.getIndexData();
        return Result.success(data);
    }

    /**
     * 电影列表（多条件筛选）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getMovieList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "18") int pageSize,
            @RequestParam(defaultValue = "now") String status,
            @RequestParam(defaultValue = "全部") String type,
            @RequestParam(defaultValue = "全部") String area,
            @RequestParam(defaultValue = "全部") String year,
            @RequestParam(defaultValue = "rating") String sort) {

        Map<String, Object> data = movieService.findByCondition(pageNum, pageSize, status, type, area, year, sort);
        return Result.success(data);
    }

    /**
     * 电影详情
     */
    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getMovieDetail(
            @PathVariable Integer id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Movie movie = movieService.getById(id);
        if (movie == null) {
            return Result.notFound();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("movie", movie);

        // 检查是否已添加想看（从 film-user 服务查询真实状态）
        boolean isWished = false;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                if (jwtUtil.validateToken(token)) {
                    // 调用 film-user 服务的 checkWish 接口
                    HttpHeaders headers = new HttpHeaders();
                    headers.set("Authorization", authHeader);
                    HttpEntity<Void> entity = new HttpEntity<>(headers);

                    String url = "http://film-user/api/user/wish/" + id;
                    Result<Map<String, Object>> wishResult = restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            entity,
                            new ParameterizedTypeReference<Result<Map<String, Object>>>() {}   //指定返回类型（泛型）
                    ).getBody();

                    if (wishResult != null && wishResult.getCode() == 200 && wishResult.getData() != null) {
                        isWished = (boolean) wishResult.getData().getOrDefault("isWished", false);
                    }
                }
            } catch (Exception e) {
                // 跨服务调用失败不影响主流程，默认为 false
            }
        }
        data.put("isWished", isWished);

        // 评论列表
        data.put("comments", commentService.findByMovieId(id));

        // 演职人员
        List<CastMember> cast = new ArrayList<>();

        // 处理导演
        if (movie.getDirector() != null && !movie.getDirector().isEmpty()) {
            String[] directors = movie.getDirector().split("[,，]");
            for (String dirName : directors) {
                dirName = dirName.trim();
                String avatar = "/static/images/people/default_cast_avatar.jpg";
                cast.add(new CastMember(dirName, "导演", avatar));
            }
        }

        // 处理演员
        if (movie.getActors() != null && !movie.getActors().isEmpty()) {
            String[] actors = movie.getActors().split("[,，]"); //按指定字符分割字符串
            for (String actorName : actors) {
                actorName = actorName.trim();
                String avatar = "/static/images/people/default_cast_avatar.jpg";
                cast.add(new CastMember(actorName, "演员", avatar));
            }
        }
        data.put("cast", cast);

        // 剧照
        List<String> photos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            photos.add(movie.getCoverImage());
        }
        data.put("photos", photos);

        // 相关电影
        data.put("relatedMovies", movieService.findRelatedMovies(id, 6));

        return Result.success(data);
    }

    /**
     * 搜索电影
     */
    @GetMapping("/search")
    public Result<Map<String, Object>> searchMovies(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "18") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "rating") String sort) {

        Map<String, Object> data = movieService.searchMovies(pageNum, pageSize, keyword, sort);
        return Result.success(data);
    }

    /**
     * 即将上映电影列表
     */
    @GetMapping("/upcoming")
    public Result<List<Movie>> getUpcomingMovies() {
        List<Movie> movies = movieService.findUpcomingMovies();
        return Result.success(movies);
    }

    /**
     * 正在热映电影列表
     */
    @GetMapping("/nowshowing")
    public Result<List<Movie>> getNowShowingMovies() {
        List<Movie> movies = movieService.findNowShowingMovies();
        return Result.success(movies);
    }

    /**
     * 正在热映电影列表（带连字符版本）
     */
    @GetMapping("/now-showing")
    public Result<List<Movie>> getNowShowingMoviesWithHyphen() {
        return getNowShowingMovies();
    }

    /**
     * 获取所有电影类型
     */
    @GetMapping("/types")
    public Result<List<String>> getAllTypes() {
        // 简化处理，实际应该从数据库查询
        List<String> types = Arrays.asList(
                "全部", "爱情", "喜剧", "动作", "悬疑", "惊悚",
                "恐怖", "科幻", "动画", "家庭", "传记", "历史",
                "战争", "犯罪", "冒险", "奇幻", "音乐", "武侠"
        );
        return Result.success(types);
    }

    /**
     * 获取所有地区
     */
    @GetMapping("/areas")
    public Result<List<String>> getAllAreas() {
        List<String> areas = Arrays.asList(
                "全部", "大陆", "美国", "韩国", "日本",
                "印度", "英国", "法国", "德国", "意大利",
                "西班牙", "泰国", "其他"
        );
        return Result.success(areas);
    }

    /**
     * 获取所有年代
     */
    @GetMapping("/years")
    public Result<List<String>> getAllYears() {
        List<String> years = Arrays.asList(
                "全部", "2024", "2023", "2022", "2021",
                "2020", "2019", "2018", "2017", "2016"
        );
        return Result.success(years);
    }

    /**
     * 获取日历数据（按日期查询上映电影）
     */
    @GetMapping("/calendar")
    public Result<Map<String, Object>> getCalendar(@RequestParam String date) {
        Map<String, Object> result = new HashMap<>();
        
        if (date.length() == 7) {
            // 查询月份数据，返回有电影上映的日期
            List<Integer> daysWithMovies = movieService.findDaysWithMovies(date);
            result.put("daysWithMovies", daysWithMovies);
        } else if (date.length() == 10) {
            // 查询具体日期的电影列表
            List<Movie> movies = movieService.findMoviesByReleaseDate(date);
            result.put("movies", movies);
        }
        
        return Result.success(result);
    }
}
