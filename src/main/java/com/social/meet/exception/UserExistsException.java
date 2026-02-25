package com.social.meet.exception;

public class UserExistsException extends RuntimeException {
    public UserExistsException(String message) {
        super(message);
    }

    public UserExistsException(String username, boolean isUsername) {
        super("Username '" + username + "' already exists. Please use a different username.");
    }
}
