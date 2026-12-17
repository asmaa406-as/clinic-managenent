
package com.clinic.exception;

public class DuplicatePhoneException extends RuntimeException {

    public DuplicatePhoneException() {
        super("A patient with this phone number already exists");
    }
}
