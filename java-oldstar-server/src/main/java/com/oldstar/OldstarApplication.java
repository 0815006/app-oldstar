package com.oldstar;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Oldstar Server 启动类
 */
@SpringBootApplication
@MapperScan("com.oldstar.mapper")
public class OldstarApplication {
    public static void main(String[] args) {
        SpringApplication.run(OldstarApplication.class, args);
    }
}
