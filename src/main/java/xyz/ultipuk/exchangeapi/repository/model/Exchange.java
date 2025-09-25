package xyz.ultipuk.exchangeapi.repository.model;

import java.math.BigDecimal;

public record Exchange(Currency baseCurrency, Currency targetCurrency, BigDecimal rate) {
}
