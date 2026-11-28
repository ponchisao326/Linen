package com.victorgponce.linen.common.yaml;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public record YamlMap(Map<String, YamlNode> entries) implements YamlNode {

    private static final YamlMap EMPTY = new YamlMap(Map.of());

    public YamlMap {
        entries = Collections.unmodifiableMap(new LinkedHashMap<>(entries));
    }

    public static YamlMap empty() {
        return EMPTY;
    }

    public YamlMap with(String key, YamlNode node) {
        Map<String, YamlNode> copy = new LinkedHashMap<>(this.entries);
        copy.put(key, node);
        return new YamlMap(copy);
    }

    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    public Set<String> keys() {
        return this.entries.keySet();
    }

    public Optional<String> scalar(String key) {
        return this.entries.get(key) instanceof YamlScalar scalar ? Optional.of(scalar.value()) : Optional.empty();
    }

    public Optional<YamlMap> map(String key) {
        return this.entries.get(key) instanceof YamlMap map ? Optional.of(map) : Optional.empty();
    }

    public List<String> scalars(String key) {
        if (!(this.entries.get(key) instanceof YamlList list)) {
            return List.of();
        }
        return list.items().stream()
                .filter(YamlScalar.class::isInstance)
                .map(item -> ((YamlScalar) item).value())
                .toList();
    }
}
