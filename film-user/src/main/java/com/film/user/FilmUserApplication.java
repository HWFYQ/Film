package com.film.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.film.user.mapper")
@ComponentScan(basePackages = {"com.film.user", "com.film.common"})
public class FilmUserApplication {

    public static void main(String[] args) {
        SpringApplication.run(FilmUserApplication.class, args);
    }
}
