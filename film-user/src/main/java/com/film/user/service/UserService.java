package com.film.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.film.common.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 多方式登录（用户名/手机号/邮箱）
     */
    User loginByAnyAccount(String account, String password);

    /**
     * 用户注册
     */
    boolean register(User user);

    /**
     * 检查账号是否已存在
     */
    boolean checkAccountExists(String account);

    /**
     * 更新用户信息
     */
    boolean updateUser(User user);
}
