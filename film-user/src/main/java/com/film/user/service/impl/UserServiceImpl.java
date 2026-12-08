package com.film.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.film.common.entity.User;
import com.film.common.exception.BusinessException;
import com.film.user.mapper.UserMapper;
import com.film.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * 用户服务实现类
 */
@Service
@RequiredArgsConstructor
//ServiceImpl：自动获得 MyBatis-Plus 提供的 CRUD 方法
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;

    @Override
    public User loginByAnyAccount(String account, String password) {
        // 支持手机号、用户名、邮箱登录，::表示引用 User 类的 getPhone() 方法
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, account)
                .or()
                .eq(User::getUsername, account)
                .or()
                .eq(User::getEmail, account);

        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            return null;
        }

        // 验证密码（明文比对）
        if (!password.equals(user.getPassword())) {
            return null;
        }

        return user;
    }

    // 用户注册
    @Override
    public boolean register(User user) {
        // 验证账号格式
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            if (!Pattern.matches("^1\\d{10}$", user.getPhone())) {
                throw new BusinessException("手机号格式不正确");
            }
        }

        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            if (!Pattern.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", user.getEmail())) {
                throw new BusinessException("邮箱格式不正确");
            }
        }

        // 检查账号是否已存在
        if (checkAccountExists(user.getPhone()) || checkAccountExists(user.getUsername()) ||
                (user.getEmail() != null && checkAccountExists(user.getEmail()))) {
            throw new BusinessException("账号已存在");
        }

        // 设置默认值，设置注册时间
        user.setRegistrationDate(LocalDateTime.now());
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        return userMapper.insert(user) > 0;
    }

    // 检查账号是否存在
    @Override
    public boolean checkAccountExists(String account) {
        if (account == null || account.isEmpty()) {
            return false;
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, account)
                .or()
                .eq(User::getUsername, account)
                .or()
                .eq(User::getEmail, account);

        return userMapper.selectCount(wrapper) > 0;
    }

    // 更新用户信息
    @Override
    public boolean updateUser(User user) {
        user.setUpdateTime(LocalDateTime.now());
        return userMapper.updateById(user) > 0;
    }
}
