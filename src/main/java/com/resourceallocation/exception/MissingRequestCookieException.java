package com.resourceallocation.exception;

public class MissingRequestCookieException extends RuntimeException {

    public MissingRequestCookieException(String message) {

        super(message);
    }
}