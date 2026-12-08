package com.film.cinema.controller;

import com.film.cinema.dto.SessionListDTO;
import com.film.cinema.mapper.SessionMapper;
import com.film.cinema.service.CinemaService;
import com.film.cinema.service.HallService;
import com.film.cinema.service.SessionService;
import com.film.common.entity.Cinema;
import com.film.common.entity.Hall;
import com.film.common.entity.Session;
import com.film.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员场次管理控制器
 */
@RestController
@RequestMapping("/admin/session")
@RequiredArgsConstructor
@CrossOrigin
public class AdminSessionController {

    private final SessionService sessionService;
    private final CinemaService cinemaService;
    private final HallService hallService;
    private final SessionMapper sessionMapper;

    /**
     * 场次列表（分页 + 多条件组合模糊查询）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getSessionList(
            @RequestParam(defaultValue = "1") int p,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String movieTitle,
            @RequestParam(required = false) String cinemaName) {
        
        int pageSize = size;
        int offset = (p - 1) * pageSize;
        
        long total = sessionMapper.countAllSessionListWithSearch(movieTitle, cinemaName);
        int totalPages = (int) Math.ceil((double) total / pageSize);
        
        List<SessionListDTO> sessions = sessionMapper.findAllSessionListWithSearch(offset, pageSize, movieTitle, cinemaName);

        Map<String, Object> result = new HashMap<>();
        result.put("list", sessions);
        result.put("total", total);
        result.put("page", p);
        result.put("totalPages", totalPages);
        return Result.success(result);
    }

    /**
     * 获取场次详情（编辑用）
     */
    @GetMapping("/edit")
    public Result<Map<String, Object>> getSession(@RequestParam Integer id) {
        Session session = sessionService.getById(id);
        if (session == null) {
            return Result.notFound();
        }
        Map<String, Object> data = new HashMap<>();
        data.put("session", session);
        return Result.success(data);
    }

    /**
     * 添加或更新场次
     */
    @PostMapping("/update")
    public Result<String> saveSession(@RequestBody Session session) {
        boolean success;
        if (session.getId() != null && session.getId() > 0) {
            success = sessionService.updateById(session);
        } else {
            success = sessionService.save(session);
        }

        if (success) {
            return Result.success(session.getId() != null ? "修改成功" : "添加成功");
        } else {
            return Result.error("操作失败");
        }
    }

    /**
     * 删除场次
     */
    @GetMapping("/delete")
    public Result<String> deleteSession(@RequestParam Integer id) {
        boolean success = sessionService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
}
