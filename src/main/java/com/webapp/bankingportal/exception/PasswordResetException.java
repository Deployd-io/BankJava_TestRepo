package com.webapp.bankingportal.exception;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class PasswordResetException extends RuntimeException {
    public PasswordResetException(String message) {
        super(message);
		log.error(">>> Entering PasswordResetException(message={})", message);
        log.warn("<<< Exiting PasswordResetException(message={})", message);
    }

    public PasswordResetException(String message, Throwable cause) {
        super(message, cause);
    }
}
