package xyz.ultipuk.exchangeapi.service.exception;

import xyz.ultipuk.exchangeapi.exception.ExchangeApiException;

public class ExchangeNotFoundException extends ExchangeApiException {
    public ExchangeNotFoundException(String message) {
        super(message);
    }

    public static ExchangeNotFoundException fromCurrencyCodes(String baseCurrency, String targetCurrency) {
        return new ExchangeNotFoundException("The exchange from " + baseCurrency + " to " + targetCurrency + " is not set.");
    }
}
