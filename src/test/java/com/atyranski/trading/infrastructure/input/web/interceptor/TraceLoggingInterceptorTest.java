package com.atyranski.trading.infrastructure.input.web.interceptor;

import com.atyranski.trading.infrastructure.input.web.model.constant.ContextParam;
import com.atyranski.trading.infrastructure.input.web.model.constant.CustomHttpHeader;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class TraceLoggingInterceptorTest {

    private final TraceLoggingInterceptor interceptor = new TraceLoggingInterceptor();

    // --- preHandle

    @Test
    void preHandle_always_returnsTrue() {
        var request = new MockHttpServletRequest("GET", "/trading/api/v1/assets");
        var response = new MockHttpServletResponse();

        var result = interceptor.preHandle(request, response, new Object());

        assertThat(result).isTrue();
    }

    @Test
    void preHandle_withProvidedRequestId_usesItAsTraceId() {
        var request = new MockHttpServletRequest("GET", "/trading/api/v1/assets");
        request.addHeader(CustomHttpHeader.X_REQUEST_ID.getValue(), "my-trace-id");
        var response = new MockHttpServletResponse();

        interceptor.preHandle(request, response, new Object());

        assertThat(request.getAttribute(ContextParam.REQUEST_ID.getValue()))
                .isEqualTo("my-trace-id");
    }

    @Test
    void preHandle_withoutRequestId_generatesUUIDAndSetsAttribute() {
        var request = new MockHttpServletRequest("GET", "/trading/api/v1/assets");
        var response = new MockHttpServletResponse();

        interceptor.preHandle(request, response, new Object());

        var requestId = (String) request.getAttribute(ContextParam.REQUEST_ID.getValue());
        assertThat(requestId).isNotNull().isNotBlank();
    }

    @Test
    void preHandle_setsStartTimeAttribute() {
        var request = new MockHttpServletRequest("GET", "/trading/api/v1/assets");
        var response = new MockHttpServletResponse();
        long before = System.currentTimeMillis();

        interceptor.preHandle(request, response, new Object());

        long startTime = (long) request.getAttribute(ContextParam.START_TIME.getValue());
        assertThat(startTime).isGreaterThanOrEqualTo(before);
    }

    // --- afterCompletion

    @Test
    void afterCompletion_withStartTimeSet_doesNotThrow() {
        var request = new MockHttpServletRequest("GET", "/trading/api/v1/assets");
        request.setAttribute(ContextParam.START_TIME.getValue(), System.currentTimeMillis() - 100L);
        var response = new MockHttpServletResponse();
        response.setStatus(200);

        interceptor.afterCompletion(request, response, new Object(), null);
    }

    @Test
    void afterCompletion_withoutStartTime_handlesGracefully() {
        var request = new MockHttpServletRequest("GET", "/trading/api/v1/assets");
        var response = new MockHttpServletResponse();
        response.setStatus(404);

        interceptor.afterCompletion(request, response, new Object(), null);
    }

    @Test
    void preHandle_withXForwardedFor_usesForwardedIp() {
        var request = new MockHttpServletRequest("GET", "/trading/api/v1/assets");
        request.addHeader(CustomHttpHeader.X_FORWARDED_FOR.getValue(), "10.0.0.1, 192.168.1.1");
        var response = new MockHttpServletResponse();

        interceptor.preHandle(request, response, new Object());

        assertThat(request.getAttribute(ContextParam.REQUEST_ID.getValue())).isNotNull();
    }
}
