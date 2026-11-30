package com.victorgponce.linen.threading;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.command.CommandFeedback;
import com.victorgponce.linen.common.command.PerfCommand;
import com.victorgponce.linen.common.concurrent.LinenExecutors;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import com.victorgponce.linen.common.message.LinenMessages;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

// Folia patch 0003 Threaded Regions CommandServerHealth
public final class TpsCommand implements RuntimeFeature {

    private static final String LITERAL = "tps";
    private static final String REPORT_EXECUTOR = "tick-statistics";
    private static final double NANOS_PER_MILLI = 1.0E6;
    private static final double PERCENT = 100.0;
    private static final double GOOD_TPS = 18.0;
    private static final double WARNING_TPS = 16.0;
    private static final double GOOD_MSPT = 40.0;
    private static final double WARNING_MSPT = 50.0;
    private static final List<TickWindow> WINDOWS = List.of(
            new TickWindow("five-seconds", TimeUnit.SECONDS.toNanos(5L)),
            new TickWindow("fifteen-seconds", TimeUnit.SECONDS.toNanos(15L)),
            new TickWindow("one-minute", TimeUnit.MINUTES.toNanos(1L)),
            new TickWindow("five-minutes", TimeUnit.MINUTES.toNanos(5L)),
            new TickWindow("fifteen-minutes", TimeUnit.MINUTES.toNanos(15L)));

    @Override
    public Feature feature() {
        return ThreadingFeatures.TICK_STATISTICS;
    }

    @Override
    public void install() {
        PerfCommand.addSubcommand(TpsCommand::literal);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> literal() {
        return Commands.literal(LITERAL).executes(context -> show(context.getSource()));
    }

    private static int show(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        TickSamples samples = TickStatistics.snapshot();
        long now = System.nanoTime();
        CompletableFuture.supplyAsync(() -> render(samples, now), LinenExecutors.virtual(REPORT_EXECUTOR))
                .whenComplete((lines, failure) -> server.execute(() -> send(source, lines, failure)));
        return Command.SINGLE_SUCCESS;
    }

    private static void send(CommandSourceStack source, List<Component> lines, Throwable failure) {
        if (failure != null) {
            Linen.LOGGER.error("Linen tick statistics failed", failure);
            CommandFeedback.send(source, LinenMessages.get("perf.tps.failed"));
            return;
        }
        lines.forEach(line -> CommandFeedback.send(source, line));
    }

    private static List<Component> render(TickSamples samples, long now) {
        List<Component> lines = new ArrayList<>();
        lines.add(LinenMessages.get("perf.tps.header"));
        for (TickWindow window : WINDOWS) {
            String label = LinenMessages.text("perf.tps.windows." + window.key(), Map.of());
            Optional<TickWindowReport> report = samples.report(now, window.nanos());
            if (report.isEmpty()) {
                lines.add(LinenMessages.get("perf.tps.empty", Map.of("window", label)));
                continue;
            }
            lines.add(LinenMessages.get("perf.tps.window", windowPlaceholders(label, report.get())));
            String loadKey = report.get().cpuMeasured() ? "perf.tps.load" : "perf.tps.load-without-cpu";
            lines.add(LinenMessages.get(loadKey, loadPlaceholders(report.get())));
        }
        return lines;
    }

    private static Map<String, String> windowPlaceholders(String label, TickWindowReport report) {
        double mspt = report.averageNanos() / NANOS_PER_MILLI;
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("window", label);
        placeholders.put("tps", decimal(report.tps()));
        placeholders.put("tps-colour", colour(report.tps() > GOOD_TPS, report.tps() > WARNING_TPS));
        placeholders.put("mspt", decimal(mspt));
        placeholders.put("mspt-colour", colour(mspt < GOOD_MSPT, mspt < WARNING_MSPT));
        placeholders.put("median", milliseconds(report.medianNanos()));
        placeholders.put("p95", milliseconds(report.percentile95Nanos()));
        placeholders.put("p99", milliseconds(report.percentile99Nanos()));
        placeholders.put("max", milliseconds(report.maxNanos()));
        return placeholders;
    }

    private static Map<String, String> loadPlaceholders(TickWindowReport report) {
        return Map.of(
                "ticks", String.valueOf(report.ticks()),
                "utilisation", String.format(Locale.ROOT, "%.1f", report.utilisation() * PERCENT),
                "cpu", decimal(report.averageCpuNanos() / NANOS_PER_MILLI));
    }

    private static String colour(boolean good, boolean warning) {
        String key = good ? "good" : warning ? "warning" : "bad";
        return LinenMessages.text("perf.tps.colour." + key, Map.of());
    }

    private static String milliseconds(long nanos) {
        return decimal(nanos / NANOS_PER_MILLI);
    }

    private static String decimal(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private record TickWindow(String key, long nanos) {
    }
}
