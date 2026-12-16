package com.sky.api.config;

import com.sky.context.BaseContext;
import com.sky.utils.JwtUtil;
import feign.Logger;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;

public class DefaultFeignConfig {
    @Bean
    public Logger.Level feginLoggerLevel(){
        return Logger.Level.FULL;
    }

    @Bean
    public RequestInterceptor requestInterceptor(){
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template){
                Long userId = BaseContext.getCurrentId();
                if(userId != null){
                    template.header("user-info", String.valueOf(userId));
                }
            }
        };
    }
}
