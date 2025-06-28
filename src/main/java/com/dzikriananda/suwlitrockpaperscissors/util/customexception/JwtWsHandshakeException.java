package com.dzikriananda.suwlitrockpaperscissors.util.customexception;

public class JwtWsHandshakeException extends RuntimeException {
    public JwtWsHandshakeException(String message) {
        super(message);
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}

