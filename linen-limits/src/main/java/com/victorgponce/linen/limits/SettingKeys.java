package com.victorgponce.linen.limits;

public final class SettingKeys {

    private SettingKeys() {
    }

    public static String fromPath(String registryPath) {
        return registryPath.replace('_', '-');
    }
}
