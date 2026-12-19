package com.example.studentmanagement.exception;

/** Thrown when a record with the same ID or code already exists. */
public class DuplicateRecordException extends SmsException {
    public DuplicateRecordException(String message) {
        super(message);
    }
}
