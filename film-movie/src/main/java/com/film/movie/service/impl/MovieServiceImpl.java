package com.film.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.film.common.entity.Movie;
import com.film.movie.mapper.MovieMapper;
import com.film.movie.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 电影服务实现类
 */
@Service
@RequiredArgsConstructor
public class MovieServiceImpl extends ServiceImpl<MovieMapper, Movie> implements MovieService {

    private final MovieMapper movieMapper;

    // 查询正在上映的电影
    @Override
    public List<Movie> findNowShowingMovies() {
        return movieMapper.findNowShowingMovies();
    }

    // 查询即将上映的电影
    @Override
    public List<Movie> findUpcomingMovies() {
        return movieMapper.findUpcomingMovies();
    }

    // 查询评分最高
    @Override
    public List<Movie> findTopRated(int limit) {
        return movieMapper.findTopRated(limit);
    }

    // 查询今日票房
    @Override
    public List<Movie> findTopBoxOfficeToday(int limit) {
        return movieMapper.findTopBoxOfficeToday(limit);
    }

    // 获取即将上映
    @Override
    public List<Movie> findMostExpected(int limit) {
        return movieMapper.findMostExpected(limit);
    }
    // 按条件查询，MyBatis-Plus 提供的动态查询构造器
    @Override
    public Map<String, Object> findByCondition(int pageNum, int pageSize, String status, String type, String area, String year, String sort) {
        Map<String, Object> params = new HashMap<>();
        params.put("pageNum", pageNum);
        params.put("pageSize", pageSize);
        params.put("status", status);
        params.put("type", type);
        params.put("area", area);
        params.put("year", year);
        params.put("sort", sort);

        // 构建查询条件
        LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<>();

        // 状态条件
        //:: 是 Java 8 的方法引用语法，在 MyBatis-Plus 中用于引用实体类的 getter 方法，替代硬编码的字段名字符串。
        if ("now".equals(status)) {
            wrapper.le(Movie::getReleaseDate, LocalDate.now());
        } else if ("upcoming".equals(status)) {
            wrapper.gt(Movie::getReleaseDate, LocalDate.now());
        }

        // 类型条件
        if (type != null && !"全部".equals(type)) {
            wrapper.like(Movie::getType, type);
        }

        // 区域条件
        if (area != null && !"全部".equals(area)) {
            wrapper.eq(Movie::getArea, area);
        }

        // 年代条件
        if (year != null && !"全部".equals(year) && !"2018及以前".equals(year)) {
            try {
                int yearInt = Integer.parseInt(year);
                wrapper.apply("YEAR(release_date) = " + yearInt);
            } catch (NumberFormatException e) {
                // 忽略解析错误
            }
        }

        // 排序条件：按评分或上映日期
        if ("rating".equals(sort)) {
            wrapper.orderByDesc(Movie::getRating);
        } else if ("date".equals(sort)) {
            wrapper.orderByDesc(Movie::getReleaseDate);
        }

        // 分页查询
        Page<Movie> page = new Page<>(pageNum, pageSize);
        Page<Movie> result = page(page, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pageNum", result.getCurrent());
        data.put("pageSize", result.getSize());
        data.put("pages", result.getPages());

        return data;
    }

    // 搜索电影
    @Override
    public Map<String, Object> searchMovies(int pageNum, int pageSize, String keyword, String sort) {
        Map<String, Object> params = new HashMap<>();
        params.put("pageNum", pageNum);
        params.put("pageSize", pageSize);
        params.put("keyword", keyword);
        params.put("sort", sort);

        LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<>();
        // 关键词搜索：标题 OR 演员 OR 导演
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Movie::getTitle, keyword)
                    .or()
                    .like(Movie::getActors, keyword)
                    .or()
                    .like(Movie::getDirector, keyword));
        }

        // 排序
        if ("rating".equals(sort)) {
            wrapper.orderByDesc(Movie::getRating);
        } else if ("date".equals(sort)) {
            wrapper.orderByDesc(Movie::getReleaseDate);
        }

        Page<Movie> page = new Page<>(pageNum, pageSize);
        Page<Movie> result = page(page, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pageNum", result.getCurrent());
        data.put("pageSize", result.getSize());
        data.put("pages", result.getPages());

        return data;
    }

    // 按日期查询
    @Override
    public List<Movie> findMoviesByReleaseDate(String date) {
        return movieMapper.findMoviesByReleaseDate(date);
    }

    // 获取指定月份的日期
    @Override
    public List<Integer> findDaysWithMovies(String yearMonth) {
        return movieMapper.findDaysWithMovies(yearMonth);
    }

    // 获取相关电影
    @Override
    public List<Movie> findRelatedMovies(int movieId, int limit) {
        Movie movie = getById(movieId);
        if (movie == null) {
            return new ArrayList<>();
        }
        return movieMapper.findRelatedMovies(movieId, movie.getType(), limit);
    }

    // 获取首页数据
    @Override
    public Map<String, Object> getIndexData() {
        Map<String, Object> data = new HashMap<>();

        // 轮播图电影
        List<Movie> nowShowing = findNowShowingMovies();
        data.put("bannerMovies", nowShowing.size() > 5 ? nowShowing.subList(0, 5) : nowShowing);

        // 正在热映
        data.put("nowShowingMovies", nowShowing);

        // 即将上映
        data.put("upcomingMovies", findUpcomingMovies());

        // 口碑榜
        data.put("rankingList", findTopRated(10));

        // 今日票房
        data.put("topBoxOfficeToday", findTopBoxOfficeToday(10));

        // 最受期待
        data.put("mostExpectedMovies", findMostExpected(10));

        // 日历数据
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        int currentYear = LocalDate.now().getYear();
        int currentMonthValue = LocalDate.now().getMonthValue();
        int todayDay = LocalDate.now().getDayOfMonth();

        data.put("todayMovies", findMoviesByReleaseDate(today));
        data.put("daysWithMovies", findDaysWithMovies(currentMonth));
        data.put("currentYear", currentYear);
        data.put("currentMonth", currentMonthValue);
        data.put("todayDate", todayDay);

        return data;
    }
}
