package com.film.cinema.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.film.cinema.mapper.HallMapper;
import com.film.cinema.service.HallService;
import com.film.common.entity.Hall;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 影厅服务实现类
 */
@Service
@RequiredArgsConstructor
public class HallServiceImpl extends ServiceImpl<HallMapper, Hall> implements HallService {

    private final HallMapper hallMapper;

    @Override
    public List<Hall> findByCinemaId(int cinemaId) {
        LambdaQueryWrapper<Hall> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hall::getCinemaId, cinemaId);
        return hallMapper.selectList(wrapper);
    }

    @Override
    public Hall findById(int id) {
        return hallMapper.findById(id);
    }
}
