package com.dongfang.gongkao;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 东方公考 题库增强版 后端 启动类
 * Spring Boot 3.5.0 / JDK 21 / MyBatis-Plus / MySQL 8 / WebSocket
 */
@SpringBootApplication
@MapperScan("com.dongfang.gongkao.mapper")
public class GongkaoApplication {

    public static void main(String[] args) {
        SpringApplication.run(GongkaoApplication.class, args);
        System.out.println("\n>>> 东方公考 Spring Boot 后端已启动，默认端口 8080 <<<\n");
    }
}
