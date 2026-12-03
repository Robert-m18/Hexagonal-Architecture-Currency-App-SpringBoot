package pl.robert.hexagonal.adapter.in.web;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.robert.hexagonal.domain.exceptions.RateUnavailableException;
import pl.robert.hexagonal.domain.exceptions.UnknownCurrencyException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(UnknownCurrencyException.class)
    ResponseEntity<ProblemDetail> handleUnknownCurrency(UnknownCurrencyException e) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        body.setTitle("Unknown currency");
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(RateUnavailableException.class)
    ResponseEntity<ProblemDetail> handleRateUnavailable(RateUnavailableException e) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Exchange rate service is temporarily unavailable");
        body.setTitle("Rate service unavailable");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .header(HttpHeaders.RETRY_AFTER, "30")
                .body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ProblemDetail> handleBadInput(IllegalArgumentException e) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        body.setTitle("Invalid request");
        return ResponseEntity.badRequest().body(body);
    }
}