package com.sky.pay;

import com.sky.api.config.DefaultFeignConfig;
import com.sky.properties.WeChatProperties;
import com.sky.utils.WeChatPayUtil;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.sky.api.client", defaultConfiguration = DefaultFeignConfig.class)
@EnableConfigurationProperties(WeChatProperties.class)
@Import(WeChatPayUtil.class)
public class PayApplication {
    public static void main(String[] args) {
        SpringApplication.run(PayApplication.class, args);
    }
}
