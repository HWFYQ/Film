package com.film.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.film.common.entity.Wish;
import com.film.user.mapper.WishMapper;
import com.film.user.service.WishService;
import com.film.user.vo.WishVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 想看服务实现类
 */
@Service
@RequiredArgsConstructor
public class WishServiceImpl extends ServiceImpl<WishMapper, Wish> implements WishService {

    private final WishMapper wishMapper;

    // 判断是否已收藏
    @Override
    public boolean isWished(Integer userId, Integer movieId) {
        LambdaQueryWrapper<Wish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Wish::getUserId, userId)
                .eq(Wish::getMovieId, movieId);
        return wishMapper.selectCount(wrapper) > 0;
    }

    // 添加或删除想看
    @Override
    public boolean toggleWish(Integer userId, Integer movieId) {
        // 检查是否已存在
        LambdaQueryWrapper<Wish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Wish::getUserId, userId)
                .eq(Wish::getMovieId, movieId);

        Wish existingWish = wishMapper.selectOne(wrapper);

        if (existingWish != null) {
            // 已存在，删除
            wishMapper.deleteById(existingWish.getId());
            return false;
        } else {
            // 不存在，添加
            Wish wish = new Wish();
            wish.setUserId(userId);
            wish.setMovieId(movieId);
            wish.setCreateTime(LocalDateTime.now());
            wish.setUpdateTime(LocalDateTime.now());
            wishMapper.insert(wish);
            return true;
        }
    }

    // 获取收藏列表
    @Override
    public Map<String, Object> getWishList(Integer userId, int pageNum, int pageSize) {
        long total = wishMapper.countWishByUserId(userId);
        // 获取列表
        int offset = (pageNum - 1) * pageSize;
        // 获取列表数据
        List<WishVO> list = wishMapper.findWishListByUserId(userId, offset, pageSize);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", list);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }
}
