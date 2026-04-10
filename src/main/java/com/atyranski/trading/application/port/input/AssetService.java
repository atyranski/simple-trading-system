package com.atyranski.trading.application.port.input;

import com.atyranski.trading.application.port.input.command.GetAssetCommand;
import com.atyranski.trading.application.port.input.dto.AssetDto;
import com.atyranski.trading.domain.exception.ResourceNotFoundException;

import java.util.List;

public interface AssetService {

    List<AssetDto> getAllAssets();

    AssetDto getAsset(GetAssetCommand request) throws ResourceNotFoundException;

}
