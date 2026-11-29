package com.victorgponce.linen.moonrise;

public final class UnloadDelayDefaults {

    static final String FORK_DEFAULT = "10s";
    static final String VANILLA_DEFAULT = "0t";

    private UnloadDelayDefaults() {
    }

    public static String vanillaFor(String configuredDefault) {
        return FORK_DEFAULT.equals(configuredDefault) ? VANILLA_DEFAULT : configuredDefault;
    }
}
