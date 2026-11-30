package com.victorgponce.linen.memory;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompactTagMapsTest {

    private static final int GENERATED_KEYS = 20;
    private static final int MAX_KEYS_CHECKED = 64;

    @Test
    void everyFeaturePathBuildsTheFastutilMap() {
        Map<String, Tag> vanilla = new HashMap<>();
        vanilla.put("value", IntTag.valueOf(1));

        assertInstanceOf(Object2ObjectOpenHashMap.class, CompactTagMaps.empty());
        assertInstanceOf(Object2ObjectOpenHashMap.class, CompactTagMaps.deepCopy(vanilla));
        assertInstanceOf(Object2ObjectOpenHashMap.class, CompactTagMaps.deepCopy(CompactTagMaps.deepCopy(vanilla)));
        assertInstanceOf(Object2ObjectOpenHashMap.class, CompactTagMaps.shallowCopy(vanilla));
    }

    @Test
    void compactTreeMatchesTheVanillaTree() {
        CompoundTag vanilla = sampleTree();
        CompoundTag compact = compactTree(vanilla);

        assertEquals(vanilla, compact);
        assertEquals(compact, vanilla);
        assertEquals(vanilla.hashCode(), compact.hashCode());
        assertEquals(vanilla.toString(), compact.toString());
    }

    @Test
    void nestedCompoundsRoundTripThroughBinaryNbt() throws IOException {
        CompoundTag vanilla = sampleTree();
        CompoundTag compact = compactTree(vanilla);

        byte[] written = write(compact);
        CompoundTag read = read(written);

        assertEquals(compact, read);
        assertEquals(vanilla, read);
        assertEquals(write(vanilla).length, written.length);
        assertEquals(compact, compactTree(read));
    }

    @Test
    void deepCopyEqualsTheSourceAndIsIndependent() {
        CompoundTag nested = new CompoundTag();
        nested.putString("inner", "value");
        ListTag list = new ListTag();
        list.add(StringTag.valueOf("first"));
        Map<String, Tag> source = CompactTagMaps.empty();
        source.put("nested", nested);
        source.put("list", list);
        source.put("number", IntTag.valueOf(7));

        Map<String, Tag> copy = CompactTagMaps.deepCopy(source);

        assertEquals(source, copy);
        assertNotSame(source.get("nested"), copy.get("nested"));
        assertNotSame(source.get("list"), copy.get("list"));
        ((CompoundTag) copy.get("nested")).putString("inner", "changed");
        ((ListTag) copy.get("list")).add(StringTag.valueOf("second"));
        copy.remove("number");
        assertEquals("value", nested.getString("inner"));
        assertEquals(1, list.size());
        assertTrue(source.containsKey("number"));
    }

    @Test
    void deepCopyFromVanillaAndCompactSourcesAgree() {
        Map<String, Tag> vanilla = new HashMap<>();
        for (int index = 0; index < GENERATED_KEYS; index++) {
            vanilla.put("key" + index, IntTag.valueOf(index));
        }
        Map<String, Tag> compact = CompactTagMaps.shallowCopy(vanilla);

        assertEquals(vanilla, CompactTagMaps.deepCopy(vanilla));
        assertEquals(vanilla, CompactTagMaps.deepCopy(compact));
        assertEquals(vanilla.hashCode(), CompactTagMaps.deepCopy(compact).hashCode());
    }

    @Test
    void shallowCopySharesValuesButNotTheMap() {
        CompoundTag nested = new CompoundTag();
        Map<String, Tag> source = CompactTagMaps.empty();
        source.put("nested", nested);

        Map<String, Tag> copy = CompactTagMaps.shallowCopy(source);
        copy.put("extra", IntTag.valueOf(1));

        assertSame(nested, copy.get("nested"));
        assertFalse(source.containsKey("extra"));
    }

    @Test
    void growingFromTheEmptyMapNeverEndsAboveTheSizedTable() throws ReflectiveOperationException {
        for (int keys = CompactTagMaps.EXPECTED_KEYS; keys <= MAX_KEYS_CHECKED; keys++) {
            Map<String, Tag> grown = CompactTagMaps.empty();
            Map<String, Tag> sized = new Object2ObjectOpenHashMap<>(keys, CompactTagMaps.LOAD_FACTOR);
            for (int index = 0; index < keys; index++) {
                grown.put("key" + index, IntTag.valueOf(index));
                sized.put("key" + index, IntTag.valueOf(index));
            }
            assertTrue(tableLength(grown) <= tableLength(sized), "keys " + keys);
        }
    }

    private static CompoundTag sampleTree() {
        CompoundTag inner = new CompoundTag();
        inner.putLong("deep", 1L);
        inner.putByteArray("bytes", new byte[] {1, 2, 3});
        CompoundTag nested = new CompoundTag();
        nested.put("inner", inner);
        nested.putBoolean("flag", true);
        ListTag entries = new ListTag();
        for (int index = 0; index < 3; index++) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("index", index);
            entries.add(entry);
        }
        CompoundTag root = new CompoundTag();
        root.putString("name", "linen");
        root.put("nested", nested);
        root.put("entries", entries);
        for (int index = 0; index < GENERATED_KEYS; index++) {
            root.putInt("key" + index, index);
        }
        return root;
    }

    private static CompoundTag compactTree(CompoundTag source) {
        CompoundTag compact = new MapBackedCompound(CompactTagMaps.empty());
        for (String key : source.getAllKeys()) {
            Tag value = source.get(key);
            compact.put(key, value instanceof CompoundTag nested ? compactTree(nested) : value.copy());
        }
        return compact;
    }

    private static byte[] write(CompoundTag tag) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        NbtIo.write(tag, new DataOutputStream(bytes));
        return bytes.toByteArray();
    }

    private static CompoundTag read(byte[] bytes) throws IOException {
        return NbtIo.read(new DataInputStream(new ByteArrayInputStream(bytes)), NbtAccounter.unlimitedHeap());
    }

    private static int tableLength(Map<String, Tag> map) throws ReflectiveOperationException {
        Field keys = Object2ObjectOpenHashMap.class.getDeclaredField("key");
        keys.setAccessible(true);
        return ((Object[]) keys.get(map)).length;
    }

    private static final class MapBackedCompound extends CompoundTag {

        private MapBackedCompound(Map<String, Tag> tags) {
            super(tags);
        }
    }
}
