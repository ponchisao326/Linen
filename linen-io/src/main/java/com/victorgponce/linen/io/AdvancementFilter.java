package com.victorgponce.linen.io;

import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;

import java.util.function.BiConsumer;

// Spigot patch 0069 Configurable Advancement Disabling in ServerAdvancementManager
public final class AdvancementFilter {

    private static final String VANILLA_NAMESPACE = "minecraft";
    private static final String RECIPES_FOLDER = "recipes/";

    private AdvancementFilter() {
    }

    public static boolean disabled(String namespace, String path, boolean recipes, boolean vanilla, boolean all) {
        if (all) {
            return true;
        }
        if (!VANILLA_NAMESPACE.equals(namespace)) {
            return false;
        }
        return vanilla || (recipes && path.startsWith(RECIPES_FOLDER));
    }

    public static BiConsumer<ResourceLocation, JsonElement> skippingDisabled(BiConsumer<ResourceLocation, JsonElement> parse) {
        boolean recipes = IoFeatures.DISABLE_RECIPE_ADVANCEMENTS.get();
        boolean vanilla = IoFeatures.DISABLE_VANILLA_ADVANCEMENTS.get();
        boolean all = IoFeatures.DISABLE_ALL_ADVANCEMENTS.get();
        if (!recipes && !vanilla && !all) {
            return parse;
        }
        return (id, json) -> {
            if (!disabled(id.getNamespace(), id.getPath(), recipes, vanilla, all)) {
                parse.accept(id, json);
            }
        };
    }
}
