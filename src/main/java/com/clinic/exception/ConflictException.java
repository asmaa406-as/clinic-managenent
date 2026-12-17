package com.clinic.exception;

// أب لكل أخطاء الـ 409
public abstract class ConflictException extends RuntimeException {

    protected ConflictException(String message) {
        super(message);
    }
}