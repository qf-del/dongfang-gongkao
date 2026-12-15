package com.dongfang.gongkao;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 东方公考 · 杨林校区 —— 公务员考试报名与刷题系统 启动类
 */
@EnableAsync
@MapperScan("com.dongfang.gongkao.mapper")
@SpringBootApplication
public class DongfangGongkaoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DongfangGongkaoApplication.class, args);
    }
}
