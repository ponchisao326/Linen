package com.victorgponce.linen.datafix;

import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;

import java.util.EnumMap;
import java.util.Map;

// Paper patch 0982 Rewrite dataconverter system
public final class DataConverterBridge {

    private static final Map<DataFixTypes, MCDataType> CONVERTED_TYPES = convertedTypes();

    private DataConverterBridge() {
    }

    public static void preload() {
        CONVERTED_TYPES.size();
    }

    public static boolean handles(DataFixTypes type, DataFixer fixer, Dynamic<?> input) {
        return CONVERTED_TYPES.containsKey(type)
            && DataConverterGuard.allowed()
            && fixer == DataFixers.getDataFixer()
            && input.getOps() == NbtOps.INSTANCE
            && input.getValue() instanceof CompoundTag;
    }

    @SuppressWarnings("unchecked")
    public static <T> Dynamic<T> convert(DataFixTypes type, Dynamic<T> input, int fromVersion, int toVersion) {
        CompoundTag converted = MCDataConverter.convertTag(CONVERTED_TYPES.get(type), (CompoundTag) input.getValue(), fromVersion, toVersion);
        return (Dynamic<T>) new Dynamic<Tag>(NbtOps.INSTANCE, converted);
    }

    private static Map<DataFixTypes, MCDataType> convertedTypes() {
        Map<DataFixTypes, MCDataType> types = new EnumMap<>(DataFixTypes.class);
        types.put(DataFixTypes.CHUNK, MCTypeRegistry.CHUNK);
        types.put(DataFixTypes.ENTITY_CHUNK, MCTypeRegistry.ENTITY_CHUNK);
        types.put(DataFixTypes.POI_CHUNK, MCTypeRegistry.POI_CHUNK);
        types.put(DataFixTypes.PLAYER, MCTypeRegistry.PLAYER);
        types.put(DataFixTypes.STRUCTURE, MCTypeRegistry.STRUCTURE);
        return types;
    }
}
