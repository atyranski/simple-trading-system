package com.atyranski.trading.application.job.simulation;

import com.atyranski.trading.application.port.output.AssetPort;
import com.atyranski.trading.domain.model.asset.Asset;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "application.job.simulation.price-updater",
        name = "enabled",
        havingValue = "true"
)
public class AssetPriceUpdaterJob {

    private final AssetPort assetPort;
    private final Random random = new Random();

    @Scheduled(cron = "${application.job.simulation.price-updater.cron:@hourly}")
    public void updatePrices() {
        log.debug("Invoked price updater job");
        List<Asset> availableAssets = assetPort.getAvailableAssets();
        availableAssets.forEach(asset -> {
            double delta = random.nextDouble(-0.5, 0.5);
            BigDecimal newPrice = asset.getPrice()
                    .add(BigDecimal.valueOf(delta))
                    .setScale(2, RoundingMode.HALF_EVEN);
            asset.setPrice(newPrice);
            asset.setUpdatedAt(Instant.now());
        });
        assetPort.updateAssets(availableAssets);
    }
}
