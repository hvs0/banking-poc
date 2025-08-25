package com.banking.poc.system2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig {

    @Bean
    public WebMvcConfigurer cors() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry r) {
                r.addMapping("/**")
                 .allowedOrigins("http://localhost:5173") 
                 .allowedMethods("*")
                 .allowedHeaders("*")
                 .allowCredentials(true);
            }
        };
    }
}
