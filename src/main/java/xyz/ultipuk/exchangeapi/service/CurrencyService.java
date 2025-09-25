package xyz.ultipuk.exchangeapi.service;

import xyz.ultipuk.exchangeapi.service.dto.CreateCurrencyDto;
import xyz.ultipuk.exchangeapi.service.dto.CurrencyDto;
import xyz.ultipuk.exchangeapi.service.dto.CurrencyListDto;

public interface CurrencyService {
    CurrencyDto createCurrency(CreateCurrencyDto payload);

    CurrencyListDto fetchAll();

    CurrencyDto fetchByCode(String code);
}
