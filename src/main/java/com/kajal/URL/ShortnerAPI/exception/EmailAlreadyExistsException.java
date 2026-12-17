package com.kajal.URL.ShortnerAPI.exception;

public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("Email already resiterd: " + email);
    }

}
