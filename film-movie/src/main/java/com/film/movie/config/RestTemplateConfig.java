package com.film.movie.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/*
* 负责创建和管理 HTTP 客户端实例，用于发送 HTTP 请求
* */
@Configuration
//标识这是一个 Spring 配置类，会被自动扫描并加载
public class RestTemplateConfig {

    /**
     * 带负载均衡的RestTemplate（用于通过服务名微服务间调用）
     * 允许使用服务名代替 IP 地址
     * eg.http://film-user/api/user/1
     */
    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /**
     * 不带负载均衡的RestTemplate（用于调用外部API，如扣子Coze）
     * eg.http://localhost:8081/api/user/1
     */
    @Bean("externalRestTemplate")
    public RestTemplate externalRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);   // 连接超时10秒
        factory.setReadTimeout(30000);      // 读取超时30秒（AI回复可能较慢）
        return new RestTemplate(factory);
    }
}
