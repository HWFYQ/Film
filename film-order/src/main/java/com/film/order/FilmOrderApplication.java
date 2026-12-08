package com.film.order;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.film.order.mapper")
@ComponentScan(basePackages = {"com.film.order", "com.film.common"})
public class FilmOrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(FilmOrderApplication.class, args);
    }
}
