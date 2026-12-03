package pl.robert.hexagonal.domain.exceptions;

public class RateUnavailableException extends RuntimeException {
    public RateUnavailableException(String message) {
        super(message);
    }

    public RateUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
