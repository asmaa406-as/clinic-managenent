package com.clinic.exception;

// أب لكل أخطاء الـ 404، عشان نمسكهم كلهم في مكان واحد
public abstract class NotFoundException extends RuntimeException {

    protected NotFoundException(String message) {
        super(message);
    }
}