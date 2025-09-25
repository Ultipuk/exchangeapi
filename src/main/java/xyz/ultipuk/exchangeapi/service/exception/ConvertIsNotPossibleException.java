package xyz.ultipuk.exchangeapi.service.exception;

import xyz.ultipuk.exchangeapi.exception.ExchangeApiException;

public class ConvertIsNotPossibleException extends ExchangeApiException {
    public ConvertIsNotPossibleException(String message) {
        super(message);
    }

    public static ConvertIsNotPossibleException fromCurrencyCodes(String baseCurrency, String targetCurrency) {
        return new ConvertIsNotPossibleException("There is no conversion from " + baseCurrency + " to " + targetCurrency + ".");
    }
}
