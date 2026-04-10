package com.atyranski.trading.infrastructure.input.web.config;

import com.atyranski.trading.infrastructure.input.web.interceptor.TraceLoggingInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final TraceLoggingInterceptor traceLoggingInterceptor;

    @Override
    public void addInterceptors(
            InterceptorRegistry registry
    ) {
        registry.addInterceptor(traceLoggingInterceptor)
                .addPathPatterns("/**");
    }
}
