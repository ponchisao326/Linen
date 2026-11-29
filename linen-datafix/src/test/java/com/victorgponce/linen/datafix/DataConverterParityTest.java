package com.victorgponce.linen.datafix;

import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class DataConverterParityTest {

    private static final String LEGACY_PLAYER = "{DataVersion:1343,Health:20.0f,Inventory:[{Slot:0b,id:\"minecraft:stone\",Count:3b,Damage:1s},{Slot:1b,id:\"minecraft:wool\",Count:1b,Damage:14s,tag:{display:{Name:\"Red\"}}},{Slot:2b,id:\"minecraft:diamond_sword\",Count:1b,Damage:5s,tag:{ench:[{id:16s,lvl:2s}]}}],EnderItems:[]}";
    private static final String LEGACY_STRUCTURE = "{DataVersion:2586,size:[1,2,1],palette:[{Name:\"minecraft:grass\"},{Name:\"minecraft:grass_block\",Properties:{snowy:\"false\"}}],blocks:[{pos:[0,0,0],state:1},{pos:[0,1,0],state:0}],entities:[]}";

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void convertsALegacyPlayerExactlyLikeDfu() throws CommandSyntaxException {
        assertParity(DataFixTypes.PLAYER, MCTypeRegistry.PLAYER, LEGACY_PLAYER, 1343);
    }

    @Test
    void convertsALegacyStructureExactlyLikeDfu() throws CommandSyntaxException {
        assertParity(DataFixTypes.STRUCTURE, MCTypeRegistry.STRUCTURE, LEGACY_STRUCTURE, 2586);
    }

    private static void assertParity(DataFixTypes vanillaType, MCDataType converterType, String snbt, int fromVersion) throws CommandSyntaxException {
        int current = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
        CompoundTag legacy = TagParser.parseTag(snbt);
        CompoundTag viaDfu = vanillaType.update(DataFixers.getDataFixer(), legacy.copy(), fromVersion, current);
        CompoundTag viaDataConverter = MCDataConverter.convertTag(converterType, legacy.copy(), fromVersion, current);

        assertNotEquals(legacy, viaDfu);
        assertEquals(viaDfu, viaDataConverter);
    }
}
