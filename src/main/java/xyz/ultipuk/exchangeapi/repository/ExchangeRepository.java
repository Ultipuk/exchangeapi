package xyz.ultipuk.exchangeapi.repository;

import xyz.ultipuk.exchangeapi.repository.model.Exchange;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ExchangeRepository {
    Optional<Exchange> fetchByCodes(String baseCurrency_code, String targetCurrencyCode);

    void create(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate);

    void update(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate);

    boolean isCurrencyExists(String currencyCode);

    List<Exchange> fetchAll();
}
