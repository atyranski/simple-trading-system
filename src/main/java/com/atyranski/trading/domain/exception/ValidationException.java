package com.atyranski.trading.domain.exception;

import java.text.MessageFormat;

public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String pattern, Object... args) {
        super(MessageFormat.format(pattern, args));
    }

}
