package xyz.ultipuk.exchangeapi.service.impl;

import xyz.ultipuk.exchangeapi.repository.CurrencyRepository;
import xyz.ultipuk.exchangeapi.repository.model.Currency;
import xyz.ultipuk.exchangeapi.service.CurrencyService;
import xyz.ultipuk.exchangeapi.service.dto.CreateCurrencyDto;
import xyz.ultipuk.exchangeapi.service.dto.CurrencyDto;
import xyz.ultipuk.exchangeapi.service.dto.CurrencyListDto;
import xyz.ultipuk.exchangeapi.service.exception.CurrencyAlreadyExistsException;
import xyz.ultipuk.exchangeapi.service.exception.CurrencyNotFoundException;

public class BaseCurrencyService implements CurrencyService {
    private final CurrencyRepository repository;

    public BaseCurrencyService(CurrencyRepository repository) {
        this.repository = repository;
    }

    @Override
    public CurrencyDto createCurrency(CreateCurrencyDto payload) {
        if (repository.fetchByCode(payload.code()).isPresent()) {
            throw new CurrencyAlreadyExistsException(payload.code());
        }

        var currency = new Currency(payload.code(), payload.fullName(), payload.sign());
        repository.create(currency);

        return new CurrencyDto(payload.code(), payload.fullName(), payload.sign());
    }

    @Override
    public CurrencyListDto fetchAll() {
        var currencies = repository.fetchAll()
                .stream()
                .map(currency -> new CurrencyDto(
                        currency.code(),
                        currency.fullName(),
                        currency.sign())
                ).toList();

        return new CurrencyListDto(currencies);
    }

    @Override
    public CurrencyDto fetchByCode(String code) {
        var currency = repository.fetchByCode(code);

        return currency.map(c -> new CurrencyDto(c.code(), c.fullName(), c.sign()))
                .orElseThrow(() -> CurrencyNotFoundException.fromCode(code));
    }
}
