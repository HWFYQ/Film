package com.film.cinema.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.film.common.entity.Hall;

import java.util.List;

/**
 * 影厅服务接口
 */
public interface HallService extends IService<Hall> {

    /**
     * 根据影院ID查询影厅列表
     */
    List<Hall> findByCinemaId(int cinemaId);

    /**
     * 根据ID查询影厅
     */
    Hall findById(int id);
}
