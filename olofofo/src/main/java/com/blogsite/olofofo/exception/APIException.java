package com.blogsite.olofofo.exception;

import java.io.Serial;

public class APIException extends RuntimeException{
    @Serial
    private static final long serialVersionUID = 1L;

    public APIException(String message, boolean b) {

    }

    public APIException(String message) {
        super(message);
    }

}
