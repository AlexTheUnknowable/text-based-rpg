package com.spellevator.util.exception;

public class InvalidInputException extends Exception{
    public InvalidInputException() {
        super();
    }
    public InvalidInputException(String message) {
        super(message);
    }
    public InvalidInputException(String message, Exception cause) {
        super(message, cause);
    }

}
