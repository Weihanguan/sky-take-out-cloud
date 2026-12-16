package com.sky.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data // Lombok 自动生成 getExcludePaths()，不用手写
@Component // 交给 Spring 管理
@ConfigurationProperties(prefix = "sky.auth") // 自动把 yaml 里的 sky.auth.excludePaths 读进来
public class AuthProperties {
    private List<String> excludePaths;
}