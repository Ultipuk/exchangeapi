package xyz.ultipuk.exchangeapi.service.dto;

import java.math.BigDecimal;

public record ExchangeDto(CurrencyDto baseCurrency, CurrencyDto targetCurrency, BigDecimal rate) {
}
