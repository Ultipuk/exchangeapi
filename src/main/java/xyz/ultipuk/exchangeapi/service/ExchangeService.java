package xyz.ultipuk.exchangeapi.service;

import xyz.ultipuk.exchangeapi.service.dto.CreateExchangeDto;
import xyz.ultipuk.exchangeapi.service.dto.ExchangeDto;
import xyz.ultipuk.exchangeapi.service.dto.ExchangeListDto;
import xyz.ultipuk.exchangeapi.service.dto.UpdateExchangeDto;

public interface ExchangeService {
    ExchangeListDto fetchAll();

    ExchangeDto create(CreateExchangeDto payload);

    ExchangeDto update(UpdateExchangeDto payload);

    ExchangeDto fetchByCodes(String baseCurrencyCode, String targetCurrencyCode);
}
