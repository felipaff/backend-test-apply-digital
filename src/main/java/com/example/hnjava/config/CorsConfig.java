package com.example.hnjava.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
@EnableConfigurationProperties(CorsProperties.class)
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer(CorsProperties props) {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                CorsRegistration reg = registry.addMapping(props.getPathPattern());

                if (!props.getAllowedOrigins().isEmpty()) {
                    reg.allowedOrigins(props.getAllowedOrigins().toArray(String[]::new));
                }
                if (!props.getAllowedMethods().isEmpty()) {
                    reg.allowedMethods(props.getAllowedMethods().toArray(String[]::new));
                }
                if (!props.getAllowedHeaders().isEmpty()) {
                    reg.allowedHeaders(props.getAllowedHeaders().toArray(String[]::new));
                }

                reg.allowCredentials(props.isAllowCredentials())
                        .maxAge(props.getMaxAgeSeconds());
            }
        };
    }
}
