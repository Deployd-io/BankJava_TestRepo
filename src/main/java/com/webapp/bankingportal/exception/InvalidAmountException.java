package com.webapp.bankingportal.exception;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class InvalidAmountException extends RuntimeException {
    
    public InvalidAmountException(String message) {
        super(message);
		log.error(">>> Entering InvalidAmountException(message={})", message);
        log.warn("<<< Exiting InvalidAmountException(message={})", message);
    }
}
