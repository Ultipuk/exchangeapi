package xyz.ultipuk.exchangeapi.service.impl;

import xyz.ultipuk.exchangeapi.repository.ExchangeRepository;
import xyz.ultipuk.exchangeapi.service.ExchangeService;
import xyz.ultipuk.exchangeapi.service.dto.*;
import xyz.ultipuk.exchangeapi.service.exception.CurrencyNotFoundException;
import xyz.ultipuk.exchangeapi.service.exception.ExchangeAlreadyExistsException;
import xyz.ultipuk.exchangeapi.service.exception.ExchangeNotFoundException;

public class BaseExchangeService implements ExchangeService {
    private final ExchangeRepository repository;

    public BaseExchangeService(ExchangeRepository repository) {
        this.repository = repository;
    }

    @Override
    public ExchangeListDto fetchAll() {
        var exchanges = repository.fetchAll();

        return new ExchangeListDto(exchanges.stream().map(exchange -> new ExchangeDto(
                new CurrencyDto(
                        exchange.baseCurrency().code(),
                        exchange.baseCurrency().fullName(),
                        exchange.baseCurrency().sign()
                ),
                new CurrencyDto(
                        exchange.targetCurrency().code(),
                        exchange.targetCurrency().fullName(),
                        exchange.targetCurrency().sign()
                ),
                exchange.rate()
        )).toList());
    }

    @Override
    public ExchangeDto create(CreateExchangeDto payload) {
        var baseCurrencyCode = payload.baseCurrencyCode();
        var targetCurrencyCode = payload.targetCurrencyCode();
        var rate = payload.rate();

        if (repository.fetchByCodes(baseCurrencyCode, targetCurrencyCode).isPresent()) {
            throw ExchangeAlreadyExistsException.fromCurrencyCodes(baseCurrencyCode, targetCurrencyCode);
        }

        if (!repository.isCurrencyExists(baseCurrencyCode)) {
            throw CurrencyNotFoundException.fromCode(baseCurrencyCode);
        }

        if (!repository.isCurrencyExists(targetCurrencyCode)) {
            throw CurrencyNotFoundException.fromCode(targetCurrencyCode);
        }

        repository.create(baseCurrencyCode, targetCurrencyCode, rate);
        var exchange = repository.fetchByCodes(baseCurrencyCode, targetCurrencyCode);

        return exchange.map(e -> new ExchangeDto(
                new CurrencyDto(
                        e.baseCurrency().code(),
                        e.baseCurrency().fullName(),
                        e.baseCurrency().sign()
                ),
                new CurrencyDto(
                        e.targetCurrency().code(),
                        e.targetCurrency().fullName(),
                        e.targetCurrency().sign()
                ),
                e.rate()
        )).orElseThrow(() -> ExchangeNotFoundException.fromCurrencyCodes(
                baseCurrencyCode,
                targetCurrencyCode
        ));
    }

    @Override
    public ExchangeDto update(UpdateExchangeDto payload) {
        var baseCurrencyCode = payload.baseCurrencyCode();
        var targetCurrencyCode = payload.targetCurrencyCode();
        var rate = payload.rate();

        if (repository.fetchByCodes(baseCurrencyCode, targetCurrencyCode).isEmpty()) {
            throw ExchangeNotFoundException.fromCurrencyCodes(baseCurrencyCode, targetCurrencyCode);
        }

        repository.update(baseCurrencyCode, targetCurrencyCode, rate);
        var exchange = repository.fetchByCodes(baseCurrencyCode, targetCurrencyCode);

        return exchange.map(e -> new ExchangeDto(
                new CurrencyDto(
                        e.baseCurrency().code(),
                        e.baseCurrency().fullName(),
                        e.baseCurrency().sign()
                ),
                new CurrencyDto(
                        e.targetCurrency().code(),
                        e.targetCurrency().fullName(),
                        e.targetCurrency().sign()
                ),
                e.rate()
        )).orElseThrow(() -> ExchangeNotFoundException.fromCurrencyCodes(
                baseCurrencyCode,
                targetCurrencyCode
        ));
    }

    @Override
    public ExchangeDto fetchByCodes(String baseCurrencyCode, String targetCurrencyCode) {
        var exchange = repository.fetchByCodes(baseCurrencyCode, targetCurrencyCode);

        return exchange.map(e -> new ExchangeDto(
                new CurrencyDto(
                        e.baseCurrency().code(),
                        e.baseCurrency().fullName(),
                        e.baseCurrency().sign()
                ),
                new CurrencyDto(
                        e.targetCurrency().code(),
                        e.targetCurrency().fullName(),
                        e.targetCurrency().sign()
                ),
                e.rate()
        )).orElseThrow(() -> ExchangeNotFoundException.fromCurrencyCodes(
                baseCurrencyCode,
                targetCurrencyCode
        ));
    }
}
