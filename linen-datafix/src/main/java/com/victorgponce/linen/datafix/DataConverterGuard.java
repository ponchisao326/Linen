package com.victorgponce.linen.datafix;

import com.victorgponce.linen.common.Linen;
import net.minecraft.util.datafix.DataFixers;
import org.spongepowered.asm.mixin.FabricUtil;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.transformer.Config;

import java.util.Set;
import java.util.TreeSet;

public final class DataConverterGuard {

    private static final String DATA_FIXER_UPPER_PACKAGE = "com.mojang.datafixers.";
    private static final Set<String> TRUSTED_MOD_PREFIXES = Set.of("fabric", "linen", "minecraft", "moonrise", "lithium", "ferritecore");

    private static volatile boolean allowed;

    private DataConverterGuard() {
    }

    public static boolean allowed() {
        return allowed;
    }

    public static void evaluate() {
        Set<String> blockingMods = modsTouchingDataFixers();
        allowed = blockingMods.isEmpty();
        if (!allowed) {
            Linen.LOGGER.warn("Linen keeps DFU for every data type because these mods change data fixers {}", blockingMods);
        }
    }

    private static Set<String> modsTouchingDataFixers() {
        String dataFixers = DataFixers.class.getName();
        String dataFixersPackage = DataFixers.class.getPackageName() + ".";
        boolean namedPackages = !dataFixersPackage.equals("net.minecraft.");
        Set<String> mods = new TreeSet<>();
        for (Config config : Mixins.getConfigs()) {
            IMixinConfig mixinConfig = config.getConfig();
            Object owner = mixinConfig.getDecoration(FabricUtil.KEY_MOD_ID);
            String mod = owner == null ? mixinConfig.getName() : owner.toString();
            if (trusted(mod)) {
                continue;
            }
            for (String target : mixinConfig.getTargets()) {
                String name = target.replace('/', '.');
                if (name.equals(dataFixers) || name.startsWith(DATA_FIXER_UPPER_PACKAGE) || (namedPackages && name.startsWith(dataFixersPackage))) {
                    mods.add(mod);
                }
            }
        }
        return mods;
    }

    private static boolean trusted(String mod) {
        return TRUSTED_MOD_PREFIXES.stream().anyMatch(mod::startsWith);
    }
}
