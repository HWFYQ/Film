package com.film.common.util;

import cn.hutool.core.util.RandomUtil;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 订单号生成工具类
 */
public class OrderNumberUtil {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 生成订单号
     * 格式: 时间戳 + 随机4位
     */
    public static String generateOrderNumber() {
        String timePart = LocalDateTime.now().format(FORMATTER);
        String randomPart = RandomUtil.randomNumbers(4);
        return timePart + randomPart;
    }

    /**
     * 生成交易号
     */
    public static String generateTransactionId() {
        return "TX" + System.currentTimeMillis() + RandomUtil.randomNumbers(6);
    }
}
