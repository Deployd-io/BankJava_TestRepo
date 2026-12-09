package com.webapp.bankingportal.exception;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
		log.error(">>> Entering NotFoundException(message={})", message);
        log.warn("<<< Exiting NotFoundException(message={})", message);
    }
}
