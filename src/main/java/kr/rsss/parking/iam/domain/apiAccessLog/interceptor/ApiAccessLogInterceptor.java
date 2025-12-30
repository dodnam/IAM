package kr.rsss.parking.iam.domain.apiAccessLog.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.rsss.parking.iam.domain.apiAccessLog.entity.ApiAccessLogEntity;
import kr.rsss.parking.iam.domain.apiAccessLog.service.ApiAccessLogService;
import kr.rsss.parking.iam.domain.user.dto.CustomUserDetails;
import kr.rsss.parking.iam.domain.user.entity.UserEntity;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ApiAccessLogInterceptor implements HandlerInterceptor {

    private final ApiAccessLogService logService;


    @Override
    public boolean preHandle(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        request.setAttribute("startTime", System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, @NonNull Object handler, Exception ex)
    {
        long elapsed = System.currentTimeMillis() - (long) request.getAttribute("startTime");

        ApiAccessLogEntity log = ApiAccessLogEntity.builder()
                .userId(getUserId())
                .method(request.getMethod())
                .uri(request.getRequestURI())
                .status(response.getStatus())
                .ip(getClientIp(request))
                .elapsedMs(elapsed)
                .created(LocalDateTime.now())
                .build();

        logService.saveAsync(log);
    }

    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null) {
            return forwarded.split(",")[0];
        }
        return request.getRemoteAddr();
    }

    private Integer getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (!(auth != null
                && auth.isAuthenticated()
                && auth.getPrincipal() instanceof CustomUserDetails user)) {
            return null;
        }

        return user.getUserId();
    }
}
