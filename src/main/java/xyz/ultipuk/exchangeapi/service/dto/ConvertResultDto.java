package xyz.ultipuk.exchangeapi.service.dto;

import java.math.BigDecimal;

public record ConvertResultDto(
        CurrencyDto baseCurrency,
        CurrencyDto targetCurrency,
        BigDecimal rate,
        BigDecimal amount,
        BigDecimal convertedAmount
) {
}
