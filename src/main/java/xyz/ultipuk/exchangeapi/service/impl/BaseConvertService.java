package xyz.ultipuk.exchangeapi.service.impl;

import xyz.ultipuk.exchangeapi.repository.ExchangeRepository;
import xyz.ultipuk.exchangeapi.service.ConvertService;
import xyz.ultipuk.exchangeapi.service.dto.ConvertDto;
import xyz.ultipuk.exchangeapi.service.dto.ConvertResultDto;
import xyz.ultipuk.exchangeapi.service.dto.CurrencyDto;
import xyz.ultipuk.exchangeapi.service.exception.ConvertIsNotPossibleException;

import java.math.BigDecimal;
import java.math.MathContext;

public class BaseConvertService implements ConvertService {
    private final ExchangeRepository repository;

    public BaseConvertService(ExchangeRepository repository) {
        this.repository = repository;
    }

    @Override
    public ConvertResultDto convert(ConvertDto payload) {
        var baseToTarget = repository.fetchByCodes(payload.baseCurrencyCode(), payload.targetCurrencyCode());

        if (baseToTarget.isPresent()) {
            var e = baseToTarget.get();

            return new ConvertResultDto(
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
                    e.rate(),
                    payload.amount(),
                    e.rate().multiply(payload.amount())
            );
        }

        var targetToBase = repository.fetchByCodes(payload.targetCurrencyCode(), payload.baseCurrencyCode());

        if (targetToBase.isPresent()) {
            var e = targetToBase.get();
            var rate = BigDecimal.ONE.divide(e.rate(), MathContext.DECIMAL64);

            return new ConvertResultDto(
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
                    rate,
                    payload.amount(),
                    rate.multiply(payload.amount())
            );
        }

        var usdToBase = repository.fetchByCodes("USD", payload.baseCurrencyCode());
        var usdToTarget = repository.fetchByCodes("USD", payload.targetCurrencyCode());

        if (usdToBase.isPresent() && usdToTarget.isPresent()) {
            var eToBase = usdToBase.get();
            var eToTarget = usdToTarget.get();
            var rate = eToTarget.rate().divide(eToBase.rate(), MathContext.DECIMAL64);

            return new ConvertResultDto(
                    new CurrencyDto(
                            eToBase.targetCurrency().code(),
                            eToBase.targetCurrency().fullName(),
                            eToBase.targetCurrency().sign()
                    ),
                    new CurrencyDto(
                            eToTarget.targetCurrency().code(),
                            eToTarget.targetCurrency().fullName(),
                            eToTarget.targetCurrency().sign()
                    ),
                    rate,
                    payload.amount(),
                    rate.multiply(payload.amount())
            );
        }

        throw ConvertIsNotPossibleException.fromCurrencyCodes(payload.baseCurrencyCode(), payload.targetCurrencyCode());
    }
}
