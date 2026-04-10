package com.atyranski.trading.infrastructure.input.web.service;

import com.atyranski.trading.infrastructure.input.web.exception.ApiRateExceededException;

public interface RateLimiterService {

    void tryConsumeRateLimited() throws ApiRateExceededException;

}
