package com.victorgponce.linen.io;

import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.concurrent.LinenExecutors;
import net.minecraft.nbt.CompoundTag;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

// Paper patch 1028 Write SavedData IO async
public final class AsyncSavedData {

    private static final String OWNER = "saved-data-io";
    private static final long DRAIN_TIMEOUT_SECONDS = 60;
    private static final ThreadLocal<Boolean> DEFERRED = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final SavedDataWriteQueue WRITES = new SavedDataWriteQueue(command -> LinenExecutors.fixed(OWNER, 1).execute(command), AsyncSavedData::logFailure);

    private AsyncSavedData() {
    }

    public static void saveLevelData(boolean flush, Runnable save) {
        boolean previous = DEFERRED.get();
        DEFERRED.set(!flush);
        try {
            save.run();
        } finally {
            DEFERRED.set(previous);
        }
    }

    public static void write(CompoundTag tag, Path path, BiConsumer<CompoundTag, Path> writer) {
        boolean deferred = DEFERRED.get();
        CompoundTag payload = deferred ? tag.copy() : tag;
        WRITES.write(path, () -> writer.accept(payload, path), deferred);
    }

    public static void drain() {
        try {
            if (!WRITES.drain(DRAIN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                Linen.LOGGER.warn("Linen stopped waiting for {} saved data writes after {} seconds", WRITES.outstanding(), DRAIN_TIMEOUT_SECONDS);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private static void logFailure(Path path, Throwable failure) {
        Linen.LOGGER.error("Could not save data {}", path, failure);
    }
}
