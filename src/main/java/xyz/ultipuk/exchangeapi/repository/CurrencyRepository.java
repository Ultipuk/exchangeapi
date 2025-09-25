package xyz.ultipuk.exchangeapi.repository;

import xyz.ultipuk.exchangeapi.repository.model.Currency;

import java.util.List;
import java.util.Optional;

public interface CurrencyRepository {
    void create(Currency currency);

    List<Currency> fetchAll();

    Optional<Currency> fetchByCode(String code);
}
