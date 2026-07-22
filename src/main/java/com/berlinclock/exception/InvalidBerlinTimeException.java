package com.berlinclock.exception;

public class InvalidBerlinTimeException extends RuntimeException{

    public InvalidBerlinTimeException(String message) {
        super(message);
    }
}
