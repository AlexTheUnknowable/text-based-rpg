package com.spellevator.util.exception;

public class InsufficientManaException extends Exception{
    public InsufficientManaException() {
        super();
    }
    public InsufficientManaException(String message) {
        super(message);
    }
    public InsufficientManaException(String message, Exception cause) {
        super(message, cause);
    }

}
