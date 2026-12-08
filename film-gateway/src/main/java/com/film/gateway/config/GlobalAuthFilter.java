package com.film.gateway.config;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 网关全局过滤器
 */
@Component
public class GlobalAuthFilter implements GlobalFilter, Ordered {

    // 不需要认证的路径
    private static final List<String> WHITE_LIST = List.of(
            "/admin/login",
            "/admin/cinema/",
            "/admin/hall/",
            "/admin/session/",
            "/admin/user/",
            "/admin/order/",
            "/admin/comment/",
            "/static/",
            "/api/user/login",
            "/api/user/register",
            "/api/user/verifycode",
            "/api/user/sendcode",
            "/api/user/check",
            "/api/user/auto-login",
            "/api/movie/list",
            "/api/movie/detail",
            "/api/movie/search",
            "/api/movie/index",
            "/api/movie/hot",
            "/api/movie/banner",
            "/api/calendar",
            "/api/movie/upcoming",
            "/api/movie/nowshowing",
            "/api/movie/now-showing",
            "/api/cinema/list",
            "/api/cinema/detail",
            "/api/cinema/select",
            "/api/cinema/session/list",
            "/api/session/detail",
            "/api/session/list",
            "/api/session/dates",
            "/api/hall/list",
            "/api/hall/detail",
            "/api/order/seats",
            "/api/order/test",
            "/api/pay/callback",
            "/api/pay/success",
            "/api/pay/error",
            "/api/comment/movie",
            "/api/comment/list"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // 白名单路径直接放行
        for (String whitePath : WHITE_LIST) {
            if (path.startsWith(whitePath)) {
                return chain.filter(exchange);
            }
        }

        // 其他路径需要登录验证
        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (authHeader == null || authHeader.isEmpty()) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
