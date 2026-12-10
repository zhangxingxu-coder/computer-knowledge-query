package com.ckq.config;

import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 监控指标配置：Micrometer 暴露搜索响应时间、错误率等指标
 * NFR-05.2
 * Actuator + Prometheus 端点由 spring-boot-starter-actuator 自动暴露
 */
@Configuration
public class MetricsConfig {

    /**
     * Timed 切面，支持 @Timed 注解方法耗时统计
     */
    @Bean
    public TimedAspect timedAspect(MeterRegistry registry) {
        return new TimedAspect(registry);
    }
}