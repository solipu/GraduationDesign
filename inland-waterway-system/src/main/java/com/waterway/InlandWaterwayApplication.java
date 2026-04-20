package com.waterway;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 内河航道典型场景声光学多模态数据库管理系统 - 启动类
 */
@SpringBootApplication
@MapperScan("com.waterway.mapper")
public class InlandWaterwayApplication {

    public static void main(String[] args) {
        SpringApplication.run(InlandWaterwayApplication.class, args);
        System.out.println("====================================================");
        System.out.println("  内河航道多模态数据库管理系统 启动成功！");
        System.out.println("  访问地址: http://localhost:8080/api");
        System.out.println("====================================================");
    }

    /**
     * 静态资源映射配置
     * 将 /uploads/** 请求映射到实际的文件系统路径
     */
    @Configuration
    static class WebConfig implements WebMvcConfigurer {
        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry) {
            // 映射头像和其他上传文件
            registry.addResourceHandler("/uploads/**")
                    .addResourceLocations("file:E:/GraduationDesign/GraduationDesign/inland-waterway-system/uploads/");
        }
    }
}
