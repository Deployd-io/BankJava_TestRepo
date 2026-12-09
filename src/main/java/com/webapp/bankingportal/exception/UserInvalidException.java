package com.webapp.bankingportal.exception;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UserInvalidException extends RuntimeException {

    public UserInvalidException(String message) {
        super(message);
		log.error(">>> Entering UserInvalidException(message={})", message);
        log.warn("<<< Exiting UserInvalidException(message={})", message);
    }
}
