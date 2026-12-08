package com.film.cinema.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.film.cinema.service.CinemaService;
import com.film.cinema.service.HallService;
import com.film.common.entity.Cinema;
import com.film.common.entity.Hall;
import com.film.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员放映厅管理控制器
 */
@RestController
@RequestMapping("/admin/hall")
@RequiredArgsConstructor
@CrossOrigin
public class AdminHallController {

    private final HallService hallService;
    private final CinemaService cinemaService;

    /**
     * 放映厅列表（分页 + 多条件组合模糊查询）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getHallList(
            @RequestParam(defaultValue = "1") int p,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String cinemaName) {

        // 如果提供了影院名称搜索条件，先查影院ID
        List<Integer> cinemaIds = null;
        if (cinemaName != null && !cinemaName.trim().isEmpty()) {
            LambdaQueryWrapper<Cinema> cinemaWrapper = new LambdaQueryWrapper<>();
            cinemaWrapper.like(Cinema::getName, cinemaName.trim());
            cinemaIds = cinemaService.list(cinemaWrapper).stream()
                    .map(Cinema::getId).collect(Collectors.toList());
            if (cinemaIds.isEmpty()) {
                Map<String, Object> data = new HashMap<>();
                data.put("list", List.of());
                data.put("total", 0L);
                data.put("page", p);
                data.put("totalPages", 0);
                return Result.success(data);
            }
        }

        LambdaQueryWrapper<Hall> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like(Hall::getName, name.trim());
        }
        if (cinemaIds != null) {
            wrapper.in(Hall::getCinemaId, cinemaIds);
        }

        Page<Hall> page = new Page<>(p, size);
        Page<Hall> result = hallService.page(page, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        data.put("page", result.getCurrent());
        data.put("totalPages", result.getPages());
        return Result.success(data);
    }

    /**
     * 获取放映厅详情（编辑用）
     */
    @GetMapping("/edit")
    public Result<Map<String, Object>> getHall(@RequestParam Integer id) {
        Hall hall = hallService.getById(id);
        if (hall == null) {
            return Result.notFound();
        }
        Map<String, Object> data = new HashMap<>();
        data.put("hall", hall);
        data.put("cinemas", cinemaService.list());
        return Result.success(data);
    }

    /**
     * 获取影院列表（新增页面用）
     */
    @GetMapping("/add")
    public Result<List<Cinema>> getCinemas() {
        return Result.success(cinemaService.list());
    }

    /**
     * 添加或更新放映厅
     */
    @PostMapping("/update")
    public Result<String> saveHall(@RequestBody Hall hall) {
        // 检查同名影厅
        if (hall.getCinemaId() != null && hall.getName() != null) {
            List<Hall> allHalls = hallService.list();
            for (Hall h : allHalls) {
                if (h.getCinemaId().equals(hall.getCinemaId())
                        && h.getName().equalsIgnoreCase(hall.getName())
                        && (hall.getId() == null || !hall.getId().equals(h.getId()))) {
                    return Result.error("该影院中已存在同名影厅 '" + hall.getName() + "'");
                }
            }
        }

        boolean success;
        if (hall.getId() != null && hall.getId() > 0) {
            success = hallService.updateById(hall);
        } else {
            success = hallService.save(hall);
        }

        if (success) {
            return Result.success(hall.getId() != null ? "修改成功" : "添加成功");
        } else {
            return Result.error("操作失败");
        }
    }

    /**
     * 删除放映厅
     */
    @GetMapping("/delete")
    public Result<String> deleteHall(@RequestParam Integer id) {
        boolean success = hallService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
}
