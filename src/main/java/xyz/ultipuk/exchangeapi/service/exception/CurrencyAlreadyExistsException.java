package xyz.ultipuk.exchangeapi.service.exception;

import xyz.ultipuk.exchangeapi.exception.ExchangeApiException;

public class CurrencyAlreadyExistsException extends ExchangeApiException {
    public CurrencyAlreadyExistsException(String message) {
        super(message);
    }

    public static CurrencyAlreadyExistsException fromCode(String currencyCode) {
        return new CurrencyAlreadyExistsException("Currency already exists: " + currencyCode);
    }
}
