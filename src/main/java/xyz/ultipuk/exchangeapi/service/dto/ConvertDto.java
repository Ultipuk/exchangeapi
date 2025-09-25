package xyz.ultipuk.exchangeapi.service.dto;

import java.math.BigDecimal;

public record ConvertDto(String baseCurrencyCode, String targetCurrencyCode, BigDecimal amount) {
}
