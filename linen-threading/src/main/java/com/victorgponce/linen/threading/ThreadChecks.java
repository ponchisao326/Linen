package com.victorgponce.linen.threading;

import com.victorgponce.linen.common.Linen;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.OptionalLong;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

// Folia patch 0003 Threaded Regions TickThread checks
public final class ThreadChecks {

    private static final String OWN_PACKAGE = "com.victorgponce.linen.threading.";
    private static final String HANDLER_MARKER = "linen$";
    private static final int MAX_SITES = 4096;
    private static final int MAX_WALKED_FRAMES = 64;
    private static final StackWalker WALKER = StackWalker.getInstance();
    private static final CallSiteLimiter LIMITER = new CallSiteLimiter(MAX_SITES, System::nanoTime);
    private static final AtomicLong FAILED_REPORTS = new AtomicLong();

    private static volatile Thread serverThread;

    private ThreadChecks() {
    }

    public static void watch(Thread thread) {
        serverThread = thread;
    }

    public static void unwatch() {
        serverThread = null;
        long failed = FAILED_REPORTS.getAndSet(0L);
        if (failed > 0L) {
            Linen.LOGGER.warn("Linen thread checks could not report {} violations", failed);
        }
    }

    public static void check(ThreadCheck check) {
        Thread watched = serverThread;
        if (watched != null && Thread.currentThread() != watched) {
            report(check);
        }
    }

    public static void check(Level level, ThreadCheck check) {
        Thread watched = serverThread;
        if (watched != null && Thread.currentThread() != watched && level instanceof ServerLevel) {
            report(check);
        }
    }

    private static void report(ThreadCheck check) {
        try {
            List<StackTraceElement> frames = WALKER.walk(stream -> stream.dropWhile(ThreadChecks::isOwnFrame)
                    .limit(MAX_WALKED_FRAMES)
                    .map(StackWalker.StackFrame::toStackTraceElement)
                    .toList());
            String site = CallSites.callSite(frames);
            OptionalLong admitted = LIMITER.admit(site, TimeUnit.SECONDS.toNanos(ThreadingFeatures.REPORT_INTERVAL_SECONDS.get()));
            if (admitted.isPresent()) {
                Linen.LOGGER.warn("Linen thread check, {} on thread {} instead of the server thread from {} with {} similar reports suppressed since the last one{}",
                        check.operation(), Thread.currentThread().getName(), site, admitted.getAsLong(), shortStack(frames));
            }
        } catch (Throwable failure) {
            FAILED_REPORTS.incrementAndGet();
        }
    }

    private static boolean isOwnFrame(StackWalker.StackFrame frame) {
        return frame.getClassName().startsWith(OWN_PACKAGE) || frame.getMethodName().contains(HANDLER_MARKER);
    }

    private static String shortStack(List<StackTraceElement> frames) {
        StringBuilder stack = new StringBuilder();
        int shown = Math.min(frames.size(), ThreadingFeatures.STACK_FRAMES.get());
        for (int index = 0; index < shown; index++) {
            stack.append(System.lineSeparator()).append("\tat ").append(frames.get(index));
        }
        return stack.toString();
    }
}
