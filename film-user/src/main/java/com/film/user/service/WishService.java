package com.film.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.film.common.entity.Wish;
import com.film.user.vo.WishVO;

import java.util.List;
import java.util.Map;

/**
 * 想看服务接口
 */
public interface WishService extends IService<Wish> {

    /**
     * 检查用户是否已添加想看
     */
    boolean isWished(Integer userId, Integer movieId);

    /**
     * 切换想看状态
     */
    boolean toggleWish(Integer userId, Integer movieId);

    /**
     * 获取用户收藏列表（分页）
     */
    Map<String, Object> getWishList(Integer userId, int pageNum, int pageSize);
}
