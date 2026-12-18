package com.petfuneral.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：上传文件静态资源映射
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${upload.path}")
    private String uploadPath;

    @Value("${upload.url-prefix}")
    private String urlPrefix;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 把 /upload/** 映射到本地磁盘目录
        String location = uploadPath.endsWith("/") ? uploadPath : uploadPath + "/";
        // 确保以 file: 前缀或绝对路径形式
        if (!location.startsWith("file:")) {
            // 转换为绝对路径
            java.io.File dir = new java.io.File(uploadPath);
            location = dir.getAbsolutePath().replace("\\", "/");
            if (!location.endsWith("/")) {
                location = location + "/";
            }
            location = "file:" + location;
        }
        registry.addResourceHandler(urlPrefix + "/**").addResourceLocations(location);
    }
}
