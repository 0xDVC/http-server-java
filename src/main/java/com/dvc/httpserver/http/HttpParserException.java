package com.dvc.httpserver.http;

public class HttpParserException extends RuntimeException {
    private final int statusCode;

    public HttpParserException(HttpStatus status) {
        super(status.getMessage());
        this.statusCode = status.getCode();
    }

    public HttpParserException(HttpStatus status, String message) {
        super(message);
        this.statusCode = status.getCode();
    }

    public HttpParserException(HttpStatus status, Throwable cause) {
        super(status.getMessage(), cause);
        this.statusCode = status.getCode();
    }

    public HttpParserException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = status.getCode();
    }

    public int getStatusCode() {
        return statusCode;
    }
}
