package com.victorgponce.linen.io.mixin.compact_advancements;

import com.google.gson.Gson;
import com.google.gson.stream.JsonWriter;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.io.CompactJsonWriters;
import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.io.Writer;

// Paper patch 1057 Disable pretty printing for advancement saving in PlayerAdvancements
@Mixin(PlayerAdvancements.class)
abstract class PlayerAdvancementsMixin {

    @WrapOperation(method = "save", at = @At(value = "INVOKE", target = "Lcom/google/gson/Gson;newJsonWriter(Ljava/io/Writer;)Lcom/google/gson/stream/JsonWriter;"))
    private JsonWriter linen$compactJson(Gson gson, Writer writer, Operation<JsonWriter> original) {
        return CompactJsonWriters.compact(original.call(gson, writer));
    }
}
