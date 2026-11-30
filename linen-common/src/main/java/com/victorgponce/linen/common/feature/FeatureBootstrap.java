package com.victorgponce.linen.common.feature;

import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.config.DecodedSettingValues;
import com.victorgponce.linen.common.config.DecodedSettings;
import com.victorgponce.linen.common.config.LinenConfigCodec;
import com.victorgponce.linen.common.config.LinenFiles;
import com.victorgponce.linen.common.yaml.YamlMap;
import net.fabricmc.loader.api.FabricLoader;

import java.util.List;

public final class FeatureBootstrap {

    private static final String CATALOG_ENTRYPOINT = "linen:features";

    private static volatile FeatureRegistry activeRegistry;

    private FeatureBootstrap() {
    }

    public static FeatureRegistry activeRegistry() {
        FeatureRegistry registry = activeRegistry;
        if (registry != null) {
            return registry;
        }
        synchronized (FeatureBootstrap.class) {
            if (activeRegistry == null) {
                YamlMap config = LinenFiles.readYaml(LinenFiles.CONFIG_FILE).content();
                FeatureRegistry created = createRegistry(config);
                applySettings(LinenConfigCodec.decodeSettingValues(config, created.features()));
                activeRegistry = created;
                logDecisions(created);
            }
            return activeRegistry;
        }
    }

    public static FeatureRegistry createRegistry(YamlMap config) {
        DecodedSettings decoded = LinenConfigCodec.decode(config);
        decoded.warnings().forEach(warning -> Linen.LOGGER.warn("Invalid {} entry, {}", LinenFiles.CONFIG_FILE, warning));
        return FeatureRegistry.create(discoverFeatures(), decoded.settings(), FabricLoader.getInstance()::isModLoaded);
    }

    public static int applySettings(DecodedSettingValues values) {
        values.warnings().forEach(warning -> Linen.LOGGER.warn("Invalid {} entry, {}", LinenFiles.CONFIG_FILE, warning));
        return values.applyAll();
    }

    private static List<Feature> discoverFeatures() {
        return FabricLoader.getInstance().getEntrypoints(CATALOG_ENTRYPOINT, FeatureCatalog.class).stream()
                .flatMap(catalog -> catalog.features().stream())
                .toList();
    }

    private static void logDecisions(FeatureRegistry registry) {
        long applied = registry.decisions().stream().filter(FeatureDecision::applied).count();
        Linen.LOGGER.info("Linen features {} applied of {}", applied, registry.decisions().size());
        for (FeatureDecision decision : registry.decisions()) {
            Linen.LOGGER.debug("Feature {} applied {} reason {} {}", decision.feature().id(), decision.applied(), decision.reason().key(), decision.detail());
        }
    }
}
