package com.atyranski.trading.application.service;

import com.atyranski.trading.application.mapper.AssetDtoMapper;
import com.atyranski.trading.application.port.input.command.GetAssetCommand;
import com.atyranski.trading.application.port.output.AssetPort;
import com.atyranski.trading.domain.exception.ResourceNotFoundException;
import com.atyranski.trading.domain.model.asset.Asset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssetManagementServiceTest {

    @Mock
    private AssetPort assetPort;

    private AssetManagementService service;

    @BeforeEach
    void setUp() {
        service = new AssetManagementService(assetPort, new AssetDtoMapper());
    }

    // --- getAllAssets

    @Test
    void getAllAssets_returnsAllMappedAssets() {
        var apple = Asset.builder().symbol("AAPL").name("Apple Inc.").price(BigDecimal.valueOf(189.12)).build();
        var microsoft = Asset.builder().symbol("MSFT").name("Microsoft").price(BigDecimal.valueOf(402.33)).build();
        when(assetPort.getAvailableAssets()).thenReturn(List.of(apple, microsoft));

        var result = service.getAllAssets();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).symbol()).isEqualTo("AAPL");
        assertThat(result.get(0).name()).isEqualTo("Apple Inc.");
        assertThat(result.get(0).price()).isEqualByComparingTo(BigDecimal.valueOf(189.12));
        assertThat(result.get(1).symbol()).isEqualTo("MSFT");
    }

    @Test
    void getAllAssets_emptyList_returnsEmpty() {
        when(assetPort.getAvailableAssets()).thenReturn(List.of());

        var result = service.getAllAssets();

        assertThat(result).isEmpty();
    }

    // --- getAsset

    @Test
    void getAsset_existingSymbol_returnsMappedDto() {
        var asset = Asset.builder().symbol("TSLA").name("Tesla").price(BigDecimal.valueOf(215.40)).build();
        when(assetPort.getAsset("TSLA")).thenReturn(Optional.of(asset));

        var result = service.getAsset(new GetAssetCommand("TSLA"));

        assertThat(result.symbol()).isEqualTo("TSLA");
        assertThat(result.name()).isEqualTo("Tesla");
        assertThat(result.price()).isEqualByComparingTo(BigDecimal.valueOf(215.40));
    }

    @Test
    void getAsset_unknownSymbol_throwsResourceNotFoundException() {
        when(assetPort.getAsset("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getAsset(new GetAssetCommand("UNKNOWN")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("UNKNOWN");
    }
}
