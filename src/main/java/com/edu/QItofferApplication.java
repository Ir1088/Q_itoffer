package com.edu;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.edu.mapper")
public class QItofferApplication {

    public static void main(String[] args) {
        SpringApplication.run(QItofferApplication.class, args);
    }

}
