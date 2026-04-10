package com.atyranski.trading.application.mapper;

import com.atyranski.trading.application.port.input.dto.AssetDto;
import com.atyranski.trading.domain.model.asset.Asset;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetDtoMapper {

    public AssetDto toDto(Asset asset) {
        return AssetDto.builder()
                .symbol(asset.getSymbol())
                .name(asset.getName())
                .price(asset.getPrice())
                .build();
    }
}
