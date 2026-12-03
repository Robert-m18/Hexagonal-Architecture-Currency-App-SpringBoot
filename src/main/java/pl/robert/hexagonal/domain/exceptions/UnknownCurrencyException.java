package pl.robert.hexagonal.domain.exceptions;

public class UnknownCurrencyException extends  RuntimeException{
   public UnknownCurrencyException(String currencyCode, Throwable cause){
        super("Unknown currency code: " + currencyCode, cause);
    }
}
