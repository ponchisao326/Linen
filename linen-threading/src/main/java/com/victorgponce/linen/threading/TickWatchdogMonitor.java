package com.victorgponce.linen.threading;

import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.concurrent.LinenExecutors;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

import java.lang.management.ManagementFactory;
import java.lang.management.MonitorInfo;
import java.lang.management.ThreadInfo;
import java.util.Locale;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

// Folia patch 0019 Add watchdog thread and Paper patch 0226 Add Early Warning Feature to WatchDog
public final class TickWatchdogMonitor implements RuntimeFeature {

    private static final String EXECUTOR = "tick-watchdog";
    private static final long POLL_NANOS = TimeUnit.SECONDS.toNanos(1L);
    private static final double NANOS_PER_SECOND = 1.0E9;
    private static final String SEPARATOR = "------------------------------";

    private final TickWatchdog watchdog = new TickWatchdog(System::nanoTime);
    private volatile Thread serverThread;
    private Future<?> monitor;

    @Override
    public Feature feature() {
        return ThreadingFeatures.TICK_WATCHDOG;
    }

    @Override
    public void install() {
        ServerLifecycleEvents.SERVER_STARTED.register(this::start);
        ServerTickEvents.START_SERVER_TICK.register(server -> this.watchdog.tickStarted());
        ServerTickEvents.END_SERVER_TICK.register(server -> this.watchdog.tickFinished());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> this.stop());
    }

    private synchronized void start(MinecraftServer server) {
        this.stop();
        this.serverThread = server.getRunningThread();
        this.monitor = LinenExecutors.fixed(EXECUTOR, 1).submit(this::watch);
    }

    private synchronized void stop() {
        this.watchdog.tickFinished();
        if (this.monitor != null) {
            this.monitor.cancel(true);
            this.monitor = null;
        }
    }

    private void watch() {
        while (!Thread.currentThread().isInterrupted()) {
            LockSupport.parkNanos(POLL_NANOS);
            long delay = TimeUnit.MILLISECONDS.toNanos(ThreadingFeatures.EARLY_WARNING_DELAY.get());
            long every = TimeUnit.MILLISECONDS.toNanos(ThreadingFeatures.EARLY_WARNING_EVERY.get());
            this.watchdog.poll(delay, every).ifPresent(this::warn);
        }
    }

    private void warn(long runningNanos) {
        try {
            Thread thread = this.serverThread;
            ThreadInfo info = ManagementFactory.getThreadMXBean().getThreadInfo(thread.threadId(), Integer.MAX_VALUE);
            String seconds = String.format(Locale.ROOT, "%.1f", runningNanos / NANOS_PER_SECOND);
            Linen.LOGGER.error("Linen tick watchdog, the server thread has been in the same tick for {} s, this is an early warning and not a crash{}", seconds, describe(info));
        } catch (RuntimeException failure) {
            Linen.LOGGER.warn("Linen tick watchdog could not dump the server thread", failure);
        }
    }

    private static String describe(ThreadInfo info) {
        String newLine = System.lineSeparator();
        StringBuilder dump = new StringBuilder(newLine).append(SEPARATOR);
        if (info == null) {
            return dump.append(newLine).append("The server thread is no longer alive").append(newLine).append(SEPARATOR).toString();
        }
        dump.append(newLine).append("Current Thread: ").append(info.getThreadName());
        dump.append(newLine).append("\tPID: ").append(info.getThreadId())
                .append(" | Suspended: ").append(info.isSuspended())
                .append(" | Native: ").append(info.isInNative())
                .append(" | State: ").append(info.getThreadState());
        if (info.getLockedMonitors().length != 0) {
            dump.append(newLine).append("\tThread is waiting on monitor(s):");
            for (MonitorInfo monitorInfo : info.getLockedMonitors()) {
                dump.append(newLine).append("\t\tLocked on:").append(monitorInfo.getLockedStackFrame());
            }
        }
        dump.append(newLine).append("\tStack:");
        for (StackTraceElement frame : info.getStackTrace()) {
            dump.append(newLine).append("\t\t").append(frame);
        }
        return dump.append(newLine).append(SEPARATOR).toString();
    }
}
