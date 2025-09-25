package xyz.ultipuk.exchangeapi.service.exception;

public class ExchangeAlreadyExistsException extends RuntimeException {
    public ExchangeAlreadyExistsException(String message) {
        super(message);
    }

    public static ExchangeAlreadyExistsException fromCurrencyCodes(String baseCurrency, String targetCurrency) {
        return new ExchangeAlreadyExistsException("The exchange from " + baseCurrency + " to " + targetCurrency + " already exists.");
    }
}
