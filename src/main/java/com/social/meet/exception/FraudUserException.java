package com.social.meet.exception;

public class FraudUserException extends RuntimeException {
    public FraudUserException(String username) {
        super("User '" + username + "' is marked as fraud and cannot perform this action");
    }
}
