package xyz.ultipuk.exchangeapi.service.exception;

import xyz.ultipuk.exchangeapi.exception.ExchangeApiException;

public class CurrencyNotFoundException extends ExchangeApiException {
    public CurrencyNotFoundException(String message) {
        super(message);
    }

    public static CurrencyNotFoundException fromCode(String currencyCode) {
        return new CurrencyNotFoundException("Currency is not found: " + currencyCode);
    }
}
