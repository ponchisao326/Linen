package com.victorgponce.linen.common;

import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.transformer.Config;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class LinenMixinAudit {

    private static final String LINEN_CONFIG_PREFIX = "linen";

    private LinenMixinAudit() {
    }

    public static void run() {
        Map<String, Set<String>> configs = new HashMap<>();
        for (Config config : Mixins.getConfigs()) {
            configs.put(config.getName(), config.getConfig().getTargets());
        }
        List<String> targets = linenTargets(configs);
        int failed = 0;
        for (String target : targets) {
            try {
                Class.forName(target, false, LinenMixinAudit.class.getClassLoader());
            } catch (Throwable failure) {
                if (failure instanceof VirtualMachineError fatal) {
                    throw fatal;
                }
                failed++;
                Linen.LOGGER.error("Linen debug could not load the mixin target {}", target, failure);
            }
        }
        Linen.LOGGER.info("Linen debug loaded {} Linen mixin targets, {} failed", targets.size(), failed);
    }

    static List<String> linenTargets(Map<String, Set<String>> configs) {
        Set<String> targets = new TreeSet<>();
        configs.forEach((name, configTargets) -> {
            if (name.startsWith(LINEN_CONFIG_PREFIX)) {
                targets.addAll(configTargets);
            }
        });
        return List.copyOf(targets);
    }
}
