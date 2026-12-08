package com.film.cinema.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.film.common.entity.Cinema;
import com.film.common.result.Result;
import com.film.cinema.service.CinemaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员影院管理控制器
 */
@RestController
@RequestMapping("/admin/cinema")
@RequiredArgsConstructor
@CrossOrigin
public class AdminCinemaController {

    private final CinemaService cinemaService;

    /**
     * 影院列表（分页 + 多条件组合模糊查询）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getCinemaList(
            @RequestParam(defaultValue = "1") int p,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String brand) {
        
        LambdaQueryWrapper<Cinema> wrapper = new LambdaQueryWrapper<>();
        
        // 影院名称模糊查询
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like(Cinema::getName, name.trim());
        }
        
        // 地址模糊查询
        if (address != null && !address.trim().isEmpty()) {
            wrapper.like(Cinema::getAddress, address.trim());
        }
        
        // 品牌模糊查询
        if (brand != null && !brand.trim().isEmpty()) {
            wrapper.like(Cinema::getBrand, brand.trim());
        }
        
        // MyBatis-Plus 分页查询
        Page<Cinema> page = new Page<>(p, size);
        Page<Cinema> result = cinemaService.page(page, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        data.put("page", result.getCurrent());
        data.put("totalPages", result.getPages());
        
        return Result.success(data);
    }

    /**
     * 获取影院详情（编辑用）
     */
    @GetMapping("/edit")
    public Result<Cinema> getCinema(@RequestParam Integer id) {
        Cinema cinema = cinemaService.getById(id);
        if (cinema == null) {
            return Result.notFound();
        }
        return Result.success(cinema);
    }

    /**
     * 添加或更新影院
     */
    @PostMapping("/update")
    public Result<String> saveCinema(@RequestBody Cinema cinema) {
        // 检查名称是否已存在（新增时）
        if (cinema.getId() == null || cinema.getId() == 0) {
            List<Cinema> allCinemas = cinemaService.list();
            for (Cinema c : allCinemas) {
                if (c.getName().equalsIgnoreCase(cinema.getName())) {
                    return Result.error("已存在同名影院，请修改影院名称后重试！");
                }
            }
        }
        
        boolean success;
        if (cinema.getId() != null && cinema.getId() > 0) {
            success = cinemaService.updateById(cinema);
        } else {
            success = cinemaService.save(cinema);
        }
        
        if (success) {
            return Result.success(cinema.getId() != null ? "修改成功" : "添加成功");
        } else {
            return Result.error("操作失败");
        }
    }

    /**
     * 删除影院
     */
    @GetMapping("/delete")
    public Result<String> deleteCinema(@RequestParam Integer id) {
        boolean success = cinemaService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
}
