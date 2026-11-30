package com.victorgponce.linen.common.feature;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

public final class Setting<T> {

    private static final Pattern KEY = Pattern.compile("[a-z][a-z0-9]*(-[a-z0-9]+)*");
    private static final String RESERVED_KEY = "apply";

    private final String key;
    private final T defaultValue;
    private final SettingType<T> type;
    private volatile T value;

    private Setting(String key, T defaultValue, SettingType<T> type) {
        if (!KEY.matcher(key).matches() || key.equals(RESERVED_KEY)) {
            throw new IllegalArgumentException("setting key " + key + " must be kebab case and not " + RESERVED_KEY);
        }
        if (type.parse(type.render(defaultValue)).isEmpty()) {
            throw new IllegalArgumentException("setting " + key + " default " + defaultValue + " is not " + type.describe());
        }
        this.key = key;
        this.defaultValue = Objects.requireNonNull(defaultValue, "defaultValue");
        this.type = type;
        this.value = defaultValue;
    }

    public static Setting<Integer> integer(String key, int defaultValue, int min, int max) {
        return new Setting<>(key, defaultValue, SettingType.integer(min, max));
    }

    public static Setting<Double> decimal(String key, double defaultValue, double min, double max) {
        return new Setting<>(key, defaultValue, SettingType.decimal(min, max));
    }

    public static Setting<Boolean> flag(String key, boolean defaultValue) {
        return new Setting<>(key, defaultValue, SettingType.flag());
    }

    public String key() {
        return this.key;
    }

    public T defaultValue() {
        return this.defaultValue;
    }

    public T get() {
        return this.value;
    }

    public String renderDefault() {
        return this.type.render(this.defaultValue);
    }

    public String describe() {
        return this.type.describe();
    }

    public Optional<SettingAssignment<T>> assignmentFor(String raw) {
        return this.type.parse(raw).map(parsed -> new SettingAssignment<>(this, parsed));
    }

    public SettingAssignment<T> defaultAssignment() {
        return new SettingAssignment<>(this, this.defaultValue);
    }

    void set(T newValue) {
        this.value = newValue;
    }
}
