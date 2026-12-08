package com.film.cinema;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.film.cinema.mapper")
@ComponentScan(basePackages = {"com.film.cinema", "com.film.common"})
@EnableDiscoveryClient
public class FilmCinemaApplication {

    public static void main(String[] args) {
        SpringApplication.run(FilmCinemaApplication.class, args);
    }
}
