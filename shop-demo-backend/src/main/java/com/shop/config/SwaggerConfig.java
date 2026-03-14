package com.shop.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger配置类
 *
 * @author claude
 * @since 2026-03-13
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("电商网站API文档")
                        .version("1.0.0")
                        .description("电商网站后端接口文档")
                        .contact(new Contact()
                                .name("claude")
                                .email("claude@example.com")));
    }
}
