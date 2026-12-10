package com.ckq.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

/**
 * 安全配置：CORS 跨域、安全响应头
 * NFR-03.1 / NFR-03.3
 * 说明：本系统采用 JWT 无状态认证（Authorization 头），不使用 Cookie，
 * 因此 CSRF 防护不适用（NFR-03 补充措施中的 CSRF 针对 Cookie 会话场景）。
 */
@Configuration
public class SecurityConfig {

    /**
     * CORS 跨域配置：允许前端跨域访问 API
     * 说明：本系统采用 JWT 无状态认证（Authorization 头），不使用 Cookie。
     * 生产环境必须将来源限制为前端部署域名，禁止使用通配符 + 凭据组合。
     */
    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // 限制为具体开发来源（生产环境需替换为前端部署域名，如 https://ckq.example.com）
        config.addAllowedOriginPattern("http://localhost:5173");
        config.addAllowedOriginPattern("http://localhost:8080");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        config.setAllowCredentials(true);
        config.addExposedHeader("Authorization");
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);

        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
        bean.setOrder(0);
        return bean;
    }
}