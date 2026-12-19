package com.example.studentmanagement.exception;

/** Thrown when a requested student, course or grade cannot be found. */
public class RecordNotFoundException extends SmsException {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
