package com.webapp.bankingportal.exception;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class InvalidOtpException extends RuntimeException {

    public InvalidOtpException(String msg) {
        super(msg);
		log.error(">>> Entering InvalidOtpException(msg={})", msg);
        log.warn("<<< Exiting InvalidOtpException(msg={})", msg);
    }
}
