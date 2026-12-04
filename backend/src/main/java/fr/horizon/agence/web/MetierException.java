package fr.horizon.agence.web;

import org.springframework.http.HttpStatus;

public class MetierException extends RuntimeException {

    private final HttpStatus status;

    public MetierException(String message) {
        this(message, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    public MetierException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
