package com.victorgponce.linen.common.message;

import com.victorgponce.linen.common.yaml.YamlMap;
import com.victorgponce.linen.common.yaml.YamlNode;
import com.victorgponce.linen.common.yaml.YamlScalar;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class MessageCatalog {

    private static final MessageCatalog EMPTY = new MessageCatalog(Map.of());
    private static final Pattern COLOR_CODE = Pattern.compile("&([0-9a-fk-or])");

    private final Map<String, String> templates;

    private MessageCatalog(Map<String, String> templates) {
        this.templates = Map.copyOf(templates);
    }

    public static MessageCatalog empty() {
        return EMPTY;
    }

    public static MessageCatalog fromYaml(YamlMap root) {
        Map<String, String> templates = new HashMap<>();
        flatten("", root, templates);
        return new MessageCatalog(templates);
    }

    public static YamlMap withDefaults(YamlMap userValues, YamlMap defaults) {
        YamlMap merged = userValues;
        for (Map.Entry<String, YamlNode> entry : defaults.entries().entrySet()) {
            YamlNode current = merged.entries().get(entry.getKey());
            if (current == null) {
                merged = merged.with(entry.getKey(), entry.getValue());
            } else if (current instanceof YamlMap currentMap && entry.getValue() instanceof YamlMap defaultMap) {
                merged = merged.with(entry.getKey(), withDefaults(currentMap, defaultMap));
            }
        }
        return merged;
    }

    public String format(String key, Map<String, String> placeholders) {
        String text = this.templates.getOrDefault(key, key);
        for (Map.Entry<String, String> placeholder : placeholders.entrySet()) {
            text = text.replace("{" + placeholder.getKey() + "}", placeholder.getValue());
        }
        return COLOR_CODE.matcher(text).replaceAll("§$1");
    }

    private static void flatten(String prefix, YamlMap section, Map<String, String> templates) {
        for (Map.Entry<String, YamlNode> entry : section.entries().entrySet()) {
            String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
            switch (entry.getValue()) {
                case YamlScalar scalar -> templates.put(key, scalar.value());
                case YamlMap child -> flatten(key, child, templates);
                default -> {
                }
            }
        }
    }
}
