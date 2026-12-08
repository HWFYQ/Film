package com.film.cinema.controller;

import com.film.cinema.service.HallService;
import com.film.common.entity.Hall;
import com.film.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 影厅控制器
 */
@RestController
@RequestMapping("/api/hall")
@RequiredArgsConstructor
@CrossOrigin
public class HallController {

    private final HallService hallService;

    /**
     * 获取影厅列表
     */
    @GetMapping("/list/{cinemaId}")
    public Result<List<Hall>> getHallList(@PathVariable Integer cinemaId) {
        List<Hall> halls = hallService.findByCinemaId(cinemaId);
        return Result.success(halls);
    }

    /**
     * 影厅详情
     */
    @GetMapping("/detail/{id}")
    public Result<Hall> getHallDetail(@PathVariable Integer id) {
        Hall hall = hallService.findById(id);
        if (hall == null) {
            return Result.notFound();
        }
        return Result.success(hall);
    }
}
