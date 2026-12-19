package com.example.studentmanagement.exception;

/** Base class for business errors raised by the student management system. */
public class SmsException extends RuntimeException {
    public SmsException(String message) {
        super(message);
    }
}
