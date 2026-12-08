package com.film.cinema.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.film.cinema.mapper.CinemaMapper;
import com.film.cinema.service.CinemaService;
import com.film.common.entity.Cinema;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 影院服务实现类
 */
@Service
@RequiredArgsConstructor
public class CinemaServiceImpl extends ServiceImpl<CinemaMapper, Cinema> implements CinemaService {

    private final CinemaMapper cinemaMapper;

    @Override
    public List<Cinema> findAllCinemas() {
        return cinemaMapper.findAll();
    }

    @Override
    public Cinema findById(int id) {
        return cinemaMapper.findById(id);
    }

    @Override
    public List<Cinema> findRelatedCinemas(int cinemaId, int limit) {
        return cinemaMapper.findRelatedCinemas(cinemaId, limit);
    }

    @Override
    public List<Cinema> findByCondition(String brand, String district, String hallType, String services) {
        return cinemaMapper.findByCondition(brand, district, hallType, services);
    }

    @Override
    public List<Cinema> findCinemasWithMovieSessions(Integer movieId, String date, String brand, String district, String hallType, String services) {
        return cinemaMapper.findCinemasWithMovieSessions(movieId, date, brand, district, hallType, services);
    }

    @Override
    public int countCinemasWithMovieSessions(Integer movieId, String date, String brand, String district, String hallType, String services) {
        return cinemaMapper.countCinemasWithMovieSessions(movieId, date, brand, district, hallType, services);
    }
}
