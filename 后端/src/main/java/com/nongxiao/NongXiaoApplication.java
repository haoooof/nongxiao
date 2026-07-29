package com.nongxiao;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 农晓 - 智慧农业病虫害诊断与知识服务平台
 *
 * @author 农晓团队
 */
@SpringBootApplication
@MapperScan("com.nongxiao.mapper")
@EnableAsync
@EnableScheduling
public class NongXiaoApplication {

    public static void main(String[] args) {
        SpringApplication.run(NongXiaoApplication.class, args);
        System.out.println("========================================");
        System.out.println("  农晓 - 智慧农业平台启动成功！");
        System.out.println("  API文档: http://localhost:8080/doc.html");
        System.out.println("========================================");
    }
}
