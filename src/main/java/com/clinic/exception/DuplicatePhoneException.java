
package com.clinic.exception;

public class DuplicatePhoneException extends ConflictException {

    public DuplicatePhoneException() {
        super("A patient with this phone number already exists");
    }
}
