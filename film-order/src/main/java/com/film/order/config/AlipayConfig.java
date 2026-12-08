package com.film.order.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 支付宝配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "alipay")
public class AlipayConfig {

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 应用私钥
     */
    private String appPrivateKey;

    /**
     * 支付宝公钥
     */
    private String alipayPublicKey;

    /**
     * 服务器异步通知页面路径（支付完成后支付宝POST回调）
     */
    private String notifyUrl;

    /**
     * 页面跳转同步通知页面路径（用户支付完成后浏览器跳转回）
     */
    private String returnUrl;
}
