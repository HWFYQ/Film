package com.film.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.film.common.entity.Movie;
import org.apache.ibatis.annotations.Mapper;

/**
 * 电影Mapper（film-user模块内使用）
 */
@Mapper
public interface MovieMapper extends BaseMapper<Movie> {
}
