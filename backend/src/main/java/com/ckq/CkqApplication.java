package com.ckq;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 计算机知识查询软件 后端启动类
 */
@SpringBootApplication
@EnableScheduling
@MapperScan("com.ckq.mapper")
public class CkqApplication {

    public static void main(String[] args) {
        SpringApplication.run(CkqApplication.class, args);
    }
}