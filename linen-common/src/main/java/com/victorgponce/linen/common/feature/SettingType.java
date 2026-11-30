package com.victorgponce.linen.common.feature;

import java.util.Optional;

public interface SettingType<T> {

    Optional<T> parse(String raw);

    String render(T value);

    String describe();

    static SettingType<Integer> integer(int min, int max) {
        return new SettingType<>() {
            @Override
            public Optional<Integer> parse(String raw) {
                try {
                    int value = Integer.parseInt(raw.trim());
                    return value >= min && value <= max ? Optional.of(value) : Optional.empty();
                } catch (NumberFormatException invalid) {
                    return Optional.empty();
                }
            }

            @Override
            public String render(Integer value) {
                return Integer.toString(value);
            }

            @Override
            public String describe() {
                return "a whole number from " + min + " to " + max;
            }
        };
    }

    static SettingType<Double> decimal(double min, double max) {
        return new SettingType<>() {
            @Override
            public Optional<Double> parse(String raw) {
                try {
                    double value = Double.parseDouble(raw.trim());
                    return value >= min && value <= max ? Optional.of(value) : Optional.empty();
                } catch (NumberFormatException invalid) {
                    return Optional.empty();
                }
            }

            @Override
            public String render(Double value) {
                return Double.toString(value);
            }

            @Override
            public String describe() {
                return "a number from " + min + " to " + max;
            }
        };
    }

    static SettingType<Boolean> flag() {
        return new SettingType<>() {
            @Override
            public Optional<Boolean> parse(String raw) {
                return switch (raw.trim()) {
                    case "true" -> Optional.of(true);
                    case "false" -> Optional.of(false);
                    default -> Optional.empty();
                };
            }

            @Override
            public String render(Boolean value) {
                return Boolean.toString(value);
            }

            @Override
            public String describe() {
                return "true or false";
            }
        };
    }
}
