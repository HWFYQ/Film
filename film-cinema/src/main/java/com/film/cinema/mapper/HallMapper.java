package com.film.cinema.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.film.common.entity.Hall;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 影厅Mapper
 */
@Mapper
public interface HallMapper extends BaseMapper<Hall> {

    /**
     * 根据ID查询影厅（只查询数据库中存在的字段）
     */
    @Select("SELECT id, cinema_id, name, seat_rows, seat_cols FROM halls WHERE id = #{id}")
    Hall findById(@Param("id") int id);
}
