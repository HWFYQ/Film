package com.film.movie.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
/**
 * Spring MVC 配置类
 * 用于配置静态资源映射和跨域访问支持
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 配置静态资源映射
     * 将 URL 路径 /static/** 映射到 classpath:/static/ 目录
     *
     * 示例：
     * 访问 http://localhost:8081/static/images/poster.jpg
     * 实际读取 resources/static/images/poster.jpg 文件
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
    }

    /**
     * 配置跨域访问（CORS）
     * 允许前端从不同域名/端口访问后端接口
     * 解决前后端分离时的跨域问题：
     * 前端运行在 http://localhost:5173
     * 后端运行在 http://localhost:8081
     * 端口不同，浏览器会拦截请求，需要配置跨域
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}