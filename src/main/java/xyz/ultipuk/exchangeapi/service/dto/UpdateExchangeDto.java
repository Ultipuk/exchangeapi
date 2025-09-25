package xyz.ultipuk.exchangeapi.service.dto;

import java.math.BigDecimal;

public record UpdateExchangeDto(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
}
