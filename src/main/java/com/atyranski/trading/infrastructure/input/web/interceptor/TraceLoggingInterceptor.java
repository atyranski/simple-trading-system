package com.atyranski.trading.infrastructure.input.web.interceptor;

import com.atyranski.trading.infrastructure.input.web.model.constant.ContextParam;
import com.atyranski.trading.infrastructure.input.web.model.constant.CustomHttpHeader;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
public class TraceLoggingInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {
        final String requestId = getRequestId(request);
        final String requestUri = getRequestUri(request);
        final String clientIp = extractClientIp(request);
        final long startedAt = System.currentTimeMillis();

        MDC.put(ContextParam.REQUEST_ID.getValue(), requestId);
        request.setAttribute(ContextParam.REQUEST_ID.getValue(), requestId);
        request.setAttribute(ContextParam.START_TIME.getValue(), startedAt);

        log.trace(
                "[clientIP: {} | requestID: {}] --> {} {}",
                clientIp, requestId, request.getMethod(), requestUri
        );

        return true;
    }

    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            @Nullable Exception ex
    ) {
        final String requestId = getRequestId(request);
        final String requestUri = getRequestUri(request);
        final String clientIp = extractClientIp(request);
        final String elapsedTime = Optional
                .ofNullable(request.getAttribute(ContextParam.START_TIME.getValue()))
                .map(time -> Long.parseLong(time.toString()))
                .map(time -> System.currentTimeMillis() - time)
                .map(Object::toString)
                .orElse("UNKNOWN");
        final HttpStatusCode statusCode = HttpStatusCode.valueOf(response.getStatus());

        log.trace(
                "[clientIP: {} | requestID: {}] <-- {} {} {} ({} ms)",
                clientIp, requestId, request.getMethod(), requestUri, statusCode, elapsedTime
        );
    }

    private String getRequestId(final HttpServletRequest request) {
        return Optional
                .ofNullable(request.getHeader(CustomHttpHeader.X_REQUEST_ID.getValue()))
                .orElse(UUID.randomUUID().toString());
    }

    private String extractClientIp(final HttpServletRequest request) {
        return Optional
                .ofNullable(request.getHeader(CustomHttpHeader.X_FORWARDED_FOR.getValue()))
                .orElse(request.getRemoteAddr().split(",")[0]);
    }

    private String getRequestUri(final HttpServletRequest request) {
        return Optional
                .ofNullable(request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI))
                .map(Object::toString)
                .orElseGet(request::getRequestURI);
    }

}
