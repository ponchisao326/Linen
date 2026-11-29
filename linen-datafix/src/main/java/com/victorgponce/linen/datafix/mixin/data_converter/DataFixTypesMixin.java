package com.victorgponce.linen.datafix.mixin.data_converter;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import com.victorgponce.linen.datafix.DataConverterBridge;
import net.minecraft.util.datafix.DataFixTypes;
import org.spongepowered.asm.mixin.Mixin;

// Paper patch 0982 Rewrite dataconverter system in DataFixTypes
@Mixin(DataFixTypes.class)
abstract class DataFixTypesMixin {

    @WrapMethod(method = "update(Lcom/mojang/datafixers/DataFixer;Lcom/mojang/serialization/Dynamic;II)Lcom/mojang/serialization/Dynamic;")
    private <T> Dynamic<T> linen$convertWithDataConverter(DataFixer fixer, Dynamic<T> input, int fromVersion, int toVersion, Operation<Dynamic<T>> original) {
        DataFixTypes type = (DataFixTypes) (Object) this;
        if (!DataConverterBridge.handles(type, fixer, input)) {
            return original.call(fixer, input, fromVersion, toVersion);
        }
        return DataConverterBridge.convert(type, input, fromVersion, toVersion);
    }
}
