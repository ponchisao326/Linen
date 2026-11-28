package com.victorgponce.linen.common.feature;

import java.util.regex.Pattern;

public record FeatureId(String module, String name) implements Comparable<FeatureId> {

    private static final Pattern KEBAB_CASE = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");

    public FeatureId {
        requireKebabCase(module, "module");
        requireKebabCase(name, "name");
    }

    public static FeatureId parse(String qualifiedId) {
        int separator = qualifiedId.indexOf('.');
        if (separator < 0) {
            throw new IllegalArgumentException("feature id must look like module.name but was " + qualifiedId);
        }
        return new FeatureId(qualifiedId.substring(0, separator), qualifiedId.substring(separator + 1));
    }

    @Override
    public int compareTo(FeatureId other) {
        return toString().compareTo(other.toString());
    }

    @Override
    public String toString() {
        return this.module + "." + this.name;
    }

    private static void requireKebabCase(String value, String part) {
        if (value == null || !KEBAB_CASE.matcher(value).matches()) {
            throw new IllegalArgumentException("feature " + part + " must be kebab case but was " + value);
        }
    }
}
