package com.atyranski.trading.application.port.output;

import com.atyranski.trading.domain.model.asset.Asset;

import java.util.List;
import java.util.Optional;

public interface AssetPort {

    List<Asset> getAvailableAssets();

    Optional<Asset> getAsset(String symbol);

    void updateAssets(List<Asset> assets);

}
