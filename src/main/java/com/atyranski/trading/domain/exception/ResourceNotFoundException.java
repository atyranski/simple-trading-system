package com.atyranski.trading.domain.exception;

import java.text.MessageFormat;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String pattern, Object... args) {
        super(MessageFormat.format(pattern, args));
    }

}
