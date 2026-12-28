package com.medicore.hms.exception;

/** A business rule was broken. The API reports it as HTTP 409 with this message. */
public class RuleViolation extends RuntimeException {
    public RuleViolation(String message) {
        super(message);
    }
}
