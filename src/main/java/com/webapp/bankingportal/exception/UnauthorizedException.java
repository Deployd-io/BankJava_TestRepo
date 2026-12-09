package com.webapp.bankingportal.exception;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
		log.error(">>> Entering UnauthorizedException(message={})", message);
        log.warn("<<< Exiting UnauthorizedException(message={})", message);
    }
}
