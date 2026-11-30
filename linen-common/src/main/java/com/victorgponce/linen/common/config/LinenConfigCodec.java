package com.victorgponce.linen.common.config;

import com.victorgponce.linen.common.feature.ApplyMode;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureId;
import com.victorgponce.linen.common.feature.Setting;
import com.victorgponce.linen.common.feature.SettingAssignment;
import com.victorgponce.linen.common.yaml.YamlMap;
import com.victorgponce.linen.common.yaml.YamlScalar;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class LinenConfigCodec {

    static final String SAFE_MODE = "safe-mode";
    static final String FEATURES = "features";
    static final String APPLY = "apply";

    private LinenConfigCodec() {
    }

    public static DecodedSettings decode(YamlMap root) {
        List<String> warnings = new ArrayList<>();
        boolean safeMode = decodeSafeMode(root, warnings);
        Map<FeatureId, ApplyMode> applyModes = new HashMap<>();
        YamlMap features = root.map(FEATURES).orElse(YamlMap.empty());
        for (String module : features.keys()) {
            YamlMap moduleSection = features.map(module).orElse(YamlMap.empty());
            for (String name : moduleSection.keys()) {
                decodeApplyMode(module, name, moduleSection, warnings).ifPresent(entry -> applyModes.put(entry.getKey(), entry.getValue()));
            }
        }
        return new DecodedSettings(new LinenSettings(safeMode, applyModes), warnings);
    }

    public static YamlMap withDefaults(YamlMap root, Collection<Feature> features) {
        YamlMap result = root.scalar(SAFE_MODE).isPresent() ? root : root.with(SAFE_MODE, new YamlScalar("false"));
        YamlMap featureSection = result.map(FEATURES).orElse(YamlMap.empty());
        for (Feature feature : features) {
            featureSection = withFeatureDefault(featureSection, feature);
        }
        return result.with(FEATURES, featureSection);
    }

    public static DecodedSettingValues decodeSettingValues(YamlMap root, Collection<Feature> features) {
        List<SettingAssignment<?>> assignments = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        YamlMap featureSection = root.map(FEATURES).orElse(YamlMap.empty());
        for (Feature feature : features) {
            YamlMap entry = featureSection.map(feature.id().module()).flatMap(module -> module.map(feature.id().name())).orElse(YamlMap.empty());
            for (Setting<?> setting : feature.settings()) {
                assignments.add(decodeSetting(feature.id(), setting, entry, warnings));
            }
        }
        return new DecodedSettingValues(assignments, warnings);
    }

    private static <T> SettingAssignment<T> decodeSetting(FeatureId id, Setting<T> setting, YamlMap entry, List<String> warnings) {
        Optional<String> raw = entry.scalar(setting.key());
        if (raw.isEmpty()) {
            return setting.defaultAssignment();
        }
        Optional<SettingAssignment<T>> parsed = setting.assignmentFor(raw.get());
        if (parsed.isEmpty()) {
            warnings.add(id + " " + setting.key() + " must be " + setting.describe() + " but was " + raw.get());
            return setting.defaultAssignment();
        }
        return parsed.get();
    }

    private static YamlMap withFeatureDefault(YamlMap featureSection, Feature feature) {
        FeatureId id = feature.id();
        YamlMap moduleSection = featureSection.map(id.module()).orElse(YamlMap.empty());
        YamlMap featureEntry = moduleSection.map(id.name()).orElse(YamlMap.empty());
        YamlMap updatedEntry = featureEntry.scalar(APPLY).isPresent() ? featureEntry : featureEntry.with(APPLY, new YamlScalar(ApplyMode.AUTO.key()));
        for (Setting<?> setting : feature.settings()) {
            if (updatedEntry.scalar(setting.key()).isEmpty()) {
                updatedEntry = updatedEntry.with(setting.key(), new YamlScalar(setting.renderDefault()));
            }
        }
        if (updatedEntry.equals(featureEntry)) {
            return featureSection;
        }
        return featureSection.with(id.module(), moduleSection.with(id.name(), updatedEntry));
    }

    private static boolean decodeSafeMode(YamlMap root, List<String> warnings) {
        Optional<String> value = root.scalar(SAFE_MODE);
        if (value.isEmpty() || value.get().equals("false")) {
            return false;
        }
        if (value.get().equals("true")) {
            return true;
        }
        warnings.add(SAFE_MODE + " must be true or false but was " + value.get());
        return false;
    }

    private static Optional<Map.Entry<FeatureId, ApplyMode>> decodeApplyMode(String module, String name, YamlMap moduleSection, List<String> warnings) {
        FeatureId id;
        try {
            id = new FeatureId(module, name);
        } catch (IllegalArgumentException invalidId) {
            warnings.add(invalidId.getMessage());
            return Optional.empty();
        }
        Optional<String> rawMode = moduleSection.map(name).flatMap(entry -> entry.scalar(APPLY));
        if (rawMode.isEmpty()) {
            return Optional.empty();
        }
        Optional<ApplyMode> mode = ApplyMode.parse(rawMode.get());
        if (mode.isEmpty()) {
            warnings.add(id + " apply must be auto, on or off but was " + rawMode.get());
            return Optional.empty();
        }
        return Optional.of(Map.entry(id, mode.get()));
    }
}
