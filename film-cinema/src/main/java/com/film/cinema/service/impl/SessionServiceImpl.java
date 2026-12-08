package com.film.cinema.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.film.cinema.mapper.SessionMapper;
import com.film.cinema.service.HallService;
import com.film.cinema.service.SessionService;
import com.film.common.entity.Hall;
import com.film.common.entity.Movie;
import com.film.common.entity.Session;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 场次服务实现类
 */
@Service
@RequiredArgsConstructor
public class SessionServiceImpl extends ServiceImpl<SessionMapper, Session> implements SessionService {

    private final SessionMapper sessionMapper;
    private final HallService hallService;

    @Override
    public List<Movie> findMoviesWithSessionsByCinemaAndDate(int cinemaId, String date) {
        return sessionMapper.findMoviesWithSessionsByCinemaAndDate(cinemaId, date);
    }

    @Override
    public List<Session> findSessionsByCinemaMovieDate(int cinemaId, int movieId, String date) {
        return sessionMapper.findSessionsByCinemaMovieDate(cinemaId, movieId, date);
    }

    @Override
    public List<Session> findByMovieAndCinema(int movieId, int cinemaId) {
        return sessionMapper.findByMovieAndCinema(movieId, cinemaId);
    }

    @Override
    public Session findById(int id) {
        Session session = sessionMapper.findById(id);
        if (session != null && session.getHallId() != null) {
            Hall hall = hallService.findById(session.getHallId());
            session.setHall(hall);
        }
        return session;
    }

    @Override
    public List<String> findShowDatesByCinema(int cinemaId) {
        return sessionMapper.findShowDatesByCinema(cinemaId);
    }

    @Override
    public List<String> findShowDatesByCinemaAndMovie(int cinemaId, int movieId) {
        return sessionMapper.findShowDatesByCinemaAndMovie(cinemaId, movieId);
    }

    @Override
    public boolean updateSeatStatus(int sessionId, String seats, String action) {
        // 由于数据库sessions表没有seat_status字段，此方法仅返回成功
        // 座位状态通过orders表管理
        return true;
    }
}
