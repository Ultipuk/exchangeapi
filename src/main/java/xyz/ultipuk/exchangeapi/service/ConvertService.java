package xyz.ultipuk.exchangeapi.service;

import xyz.ultipuk.exchangeapi.service.dto.ConvertDto;
import xyz.ultipuk.exchangeapi.service.dto.ConvertResultDto;

public interface ConvertService {
    ConvertResultDto convert(ConvertDto payload);
}
