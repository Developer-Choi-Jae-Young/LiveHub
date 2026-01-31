package org.example.livehub.exception;

public class StreamInfoNotFoundException extends RuntimeException {
    public StreamInfoNotFoundException(String message) {
        super(message);
    }
    
    public StreamInfoNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
