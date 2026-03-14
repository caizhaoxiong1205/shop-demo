package com.shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 电商网站应用启动类
 *
 * @author claude
 * @since 2026-03-13
 */
@SpringBootApplication
public class ShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("电商网站启动成功！");
        System.out.println("Swagger文档地址: http://localhost:8080/api/doc.html");
        System.out.println("========================================\n");
    }
}
