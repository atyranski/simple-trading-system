package com.atyranski.trading.application.service;

import com.atyranski.trading.application.mapper.AssetDtoMapper;
import com.atyranski.trading.application.port.input.AssetService;
import com.atyranski.trading.application.port.input.command.GetAssetCommand;
import com.atyranski.trading.application.port.input.dto.AssetDto;
import com.atyranski.trading.application.port.output.AssetPort;
import com.atyranski.trading.domain.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetManagementService implements AssetService {

    private final AssetPort assetPort;
    private final AssetDtoMapper assetDtoMapper;

    @Override
    public List<AssetDto> getAllAssets() {
        return assetPort.getAvailableAssets().stream()
                .map(assetDtoMapper::toDto)
                .toList();
    }

    @Override
    public AssetDto getAsset(GetAssetCommand request) throws ResourceNotFoundException {
        return assetPort.getAsset(request.symbol())
                .map(assetDtoMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "There is no Asset of symbol ''{0}''", request.symbol()
                ));
    }
}
