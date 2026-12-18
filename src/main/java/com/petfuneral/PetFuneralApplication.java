package com.petfuneral;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 宠物殡葬管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.petfuneral.mapper")
@EnableAsync
public class PetFuneralApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetFuneralApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  宠物殡葬管理系统后端启动成功");
        System.out.println("  接口文档: http://localhost:8080/swagger-ui.html");
        System.out.println("========================================\n");
    }
}
