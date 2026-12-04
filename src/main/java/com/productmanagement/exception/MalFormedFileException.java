package com.productmanagement.exception;

public class MalFormedFileException extends RuntimeException {
    public MalFormedFileException(String message) {
        super(message);
    }

    public MalFormedFileException(String message, Throwable cause) {
        super(message, cause);
    }
}