package com.film.common.util;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.RandomUtil;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 验证码工具类
 */
public class VerifyCodeUtil {

    /**
     * 生成验证码图片
     * @param width 图片宽度
     * @param height 图片高度
     * @param length 验证码长度
     * @return 包含code和image的Map
     */
    public static Map<String, Object> generateCode(int width, int height, int length) {
        // 使用Hutool生成验证码
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(width, height, length, 30);

        // 设置背景色
        captcha.setBackground(Color.WHITE);

        // 设置验证码字体颜色
        captcha.setFont(new Font("Arial", Font.BOLD, 20));

        // 获取验证码
        String code = captcha.getCode();

        // 获取图片的base64编码
        String imageBase64 = captcha.getImageBase64();

        Map<String, Object> result = new HashMap<>();
        result.put("code", code);
        result.put("image", "data:image/png;base64," + imageBase64);

        return result;
    }

    /**
     * 生成4位数字验证码
     */
    public static Map<String, Object> generate4DigitCode() {
        return generateCode(100, 40, 4);
    }
}
