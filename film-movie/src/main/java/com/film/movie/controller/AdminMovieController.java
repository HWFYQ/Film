package com.film.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.film.common.entity.Movie;
import com.film.common.result.Result;
import com.film.movie.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员电影管理控制器
 */
@RestController
@RequestMapping("/admin/movie")
@RequiredArgsConstructor
@CrossOrigin
public class AdminMovieController {

    private final MovieService movieService;

    /**
     * 电影列表（分页 + 多条件组合模糊查询）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getMovieList(
            @RequestParam(defaultValue = "1") int p,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String type) {
        
        LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<>();
        
        // 电影名称模糊查询
        if (title != null && !title.trim().isEmpty()) {
            wrapper.like(Movie::getTitle, title.trim());
        }
        
        // 类型模糊查询
        if (type != null && !type.trim().isEmpty()) {
            wrapper.like(Movie::getType, type.trim());
        }
        
        // 按上映时间降序排序
        wrapper.orderByAsc(Movie::getReleaseDate);
        
        // MyBatis-Plus 分页查询
        Page<Movie> page = new Page<>(p, size);
        Page<Movie> result = movieService.page(page, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        data.put("page", result.getCurrent());
        data.put("totalPages", result.getPages());
        
        return Result.success(data);
    }

    /**
     * 获取电影详情（编辑用）
     */
    @GetMapping("/edit")
    public Result<Movie> getMovie(@RequestParam Integer id) {
        Movie movie = movieService.getById(id);
        if (movie == null) {
            return Result.notFound();
        }
        return Result.success(movie);
    }

    /**
     * 添加或更新电影
     */
    @PostMapping("/update")
    public Result<String> saveMovie(@RequestBody Movie movie) {
        boolean success;
        if (movie.getId() != null && movie.getId() > 0) {
            success = movieService.updateById(movie);
        } else {
            success = movieService.save(movie);
        }
        
        if (success) {
            return Result.success(movie.getId() != null ? "修改成功" : "添加成功");
        } else {
            return Result.error("操作失败");
        }
    }

    /**
     * 删除电影
     */
    @GetMapping("/delete")
    public Result<String> deleteMovie(@RequestParam Integer id) {
        // 检查是否有关联的排片（简化处理，实际应检查场次表）
        // 这里暂时直接删除
        boolean success = movieService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败，该电影可能已安排排片场次");
        }
    }

    /**
     * 切换电影状态（上线/下线）
     */
    @GetMapping("/toggleStatus")
    public Result<Map<String, Object>> toggleStatus(@RequestParam Integer id) {
        Movie movie = movieService.getById(id);
        if (movie == null) {
            return Result.error("电影不存在");
        }
        
        // 切换 isnowshowing：1表示上线（正在热映），0表示下线
        int newStatus = movie.getIsNowShowing() == null || movie.getIsNowShowing() == 0 ? 1 : 0;
        movie.setIsNowShowing(newStatus);
        movieService.updateById(movie);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("newStatus", newStatus);
        
        return Result.success(result);
    }
}