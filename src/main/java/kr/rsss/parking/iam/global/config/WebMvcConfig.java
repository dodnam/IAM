package kr.rsss.parking.iam.global.config;

import kr.rsss.parking.iam.domain.apiAccessLog.interceptor.ApiAccessLogInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final ApiAccessLogInterceptor apiAccessLogInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(apiAccessLogInterceptor)
                .addPathPatterns("/api/**", "/sso/**"); // 들어올 애들
//                .excludePathPatterns( // 뺄 애들
//                        "/sso/**",
//                        "/v3/api-docs/**",
//                        "/swagger-ui/**",
//                        "/error"
//                );
    }
}
