package com.atyranski.trading.application.job.simulation;

import com.atyranski.trading.application.port.output.AssetPort;
import com.atyranski.trading.domain.model.asset.Asset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssetPriceUpdaterJobTest {

    @Mock
    private AssetPort assetPort;

    @InjectMocks
    private AssetPriceUpdaterJob job;

    // --- getAvailableAssets

    @Test
    void updatePrices_callsUpdateAssetsWithAllAvailableAssets() {
        var asset = Asset.builder()
                .symbol("AAPL")
                .price(BigDecimal.valueOf(189.12))
                .build();
        when(assetPort.getAvailableAssets()).thenReturn(List.of(asset));

        job.updatePrices();

        verify(assetPort).getAvailableAssets();
        verify(assetPort).updateAssets(anyList());
        assertThat(asset.getPrice()).isNotNull();
        assertThat(asset.getPrice().scale()).isEqualTo(2);
        assertThat(asset.getUpdatedAt()).isNotNull();
    }
}
