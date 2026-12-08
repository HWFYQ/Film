package com.film.movie;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.film.movie.mapper")
@ComponentScan(basePackages = {"com.film.movie", "com.film.common"})
public class FilmMovieApplication {

    public static void main(String[] args) {
        SpringApplication.run(FilmMovieApplication.class, args);
    }
}
