package com.victorgponce.linen.io;

import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.concurrent.LinenExecutors;
import net.minecraft.server.players.GameProfileCache;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

// Paper patch 0097 Async GameProfileCache saving
public final class UserCacheSaves {

    private static final String OWNER = "usercache";
    private static final long FLUSH_TIMEOUT_SECONDS = 10;
    private static final CoalescedSave SAVES = new CoalescedSave(command -> executor().execute(command));

    private UserCacheSaves() {
    }

    public static void request(Runnable save) {
        SAVES.request(save);
    }

    public static void flush() {
        try {
            executor().submit(() -> { }).get(FLUSH_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException | TimeoutException exception) {
            Linen.LOGGER.warn("Linen could not flush the user cache before stopping", exception);
        }
    }

    public static void holdUntilStop() {
        SAVES.holdUntilReleased();
    }

    public static void defer() {
        SAVES.defer();
    }

    public static void saveHeld(GameProfileCache cache) {
        if (cache == null) {
            return;
        }
        if (SAVES.releaseHeld(cache::save)) {
            Linen.LOGGER.info("Linen saving usercache.json on stop");
            flush();
        }
    }

    private static ExecutorService executor() {
        return LinenExecutors.fixed(OWNER, 1);
    }
}
