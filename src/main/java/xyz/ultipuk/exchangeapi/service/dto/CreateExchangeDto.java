package xyz.ultipuk.exchangeapi.service.dto;

import java.math.BigDecimal;

public record CreateExchangeDto(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
}
