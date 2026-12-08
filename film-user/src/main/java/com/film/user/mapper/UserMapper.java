package com.film.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.film.common.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper
 * 继承了 BaseMapper<User>，提供内置的 CRUD 方法
 * MyBatis-Plus 自动提供了所有 CRUD 方法
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
