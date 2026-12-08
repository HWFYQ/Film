package com.film.cinema.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 场次列表DTO（包含关联信息）
 */
@Data
public class SessionListDTO {
    private Integer id;
    private Integer hallId;
    private Integer movieId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal price;
    private String lang;
    private String hallName;
    private String movieTitle;
    private String cinemaName;
}
