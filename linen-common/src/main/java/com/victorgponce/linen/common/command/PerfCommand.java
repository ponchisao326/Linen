package com.victorgponce.linen.common.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.concurrent.LinenExecutors;
import com.victorgponce.linen.common.config.DecodedSettingValues;
import com.victorgponce.linen.common.config.LinenConfigCodec;
import com.victorgponce.linen.common.config.LinenFiles;
import com.victorgponce.linen.common.feature.FeatureBootstrap;
import com.victorgponce.linen.common.feature.FeatureDecision;
import com.victorgponce.linen.common.feature.FeatureRegistry;
import com.victorgponce.linen.common.message.LinenMessages;
import com.victorgponce.linen.common.message.MessageCatalog;
import com.victorgponce.linen.common.yaml.YamlMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.MinecraftServer;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

public final class PerfCommand {

    private static final String LITERAL = "perf";
    private static final int ADMIN_PERMISSION_LEVEL = 4;
    private static final String RELOAD_EXECUTOR = "reload";
    private static final List<Supplier<LiteralArgumentBuilder<CommandSourceStack>>> SUBCOMMANDS = new CopyOnWriteArrayList<>();

    private PerfCommand() {
    }

    public static void addSubcommand(Supplier<LiteralArgumentBuilder<CommandSourceStack>> subcommand) {
        SUBCOMMANDS.add(subcommand);
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> perf = Commands.literal(LITERAL)
                .requires(source -> source.hasPermission(ADMIN_PERMISSION_LEVEL))
                .then(Commands.literal("status").executes(context -> showStatus(context.getSource())))
                .then(Commands.literal("reload").executes(context -> reload(context.getSource())));
        SUBCOMMANDS.forEach(subcommand -> perf.then(subcommand.get()));
        dispatcher.register(perf);
    }

    private static int showStatus(CommandSourceStack source) {
        FeatureRegistry registry = FeatureBootstrap.activeRegistry();
        long applied = registry.decisions().stream().filter(FeatureDecision::applied).count();
        Map<String, String> totals = Map.of("applied", String.valueOf(applied), "total", String.valueOf(registry.decisions().size()));
        CommandFeedback.send(source, LinenMessages.get("perf.status.header", totals));
        for (FeatureDecision decision : registry.decisions()) {
            String key = decision.applied() ? "perf.status.applied" : "perf.status.disabled";
            Map<String, String> line = Map.of("feature", decision.feature().id().toString(), "reason", reasonText(decision));
            CommandFeedback.send(source, LinenMessages.get(key, line));
        }
        return Command.SINGLE_SUCCESS;
    }

    private static String reasonText(FeatureDecision decision) {
        return LinenMessages.text("perf.reason." + decision.reason().key(), Map.of("detail", decision.detail()));
    }

    private static int reload(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        CompletableFuture.supplyAsync(PerfCommand::readReloadedState, LinenExecutors.virtual(RELOAD_EXECUTOR))
                .whenComplete((reloaded, failure) -> server.execute(() -> finishReload(source, reloaded, failure)));
        return Command.SINGLE_SUCCESS;
    }

    private static ReloadedState readReloadedState() {
        YamlMap config = LinenFiles.readYaml(LinenFiles.CONFIG_FILE).content();
        FeatureRegistry registry = FeatureBootstrap.createRegistry(config);
        DecodedSettingValues settings = LinenConfigCodec.decodeSettingValues(config, FeatureBootstrap.activeRegistry().features());
        return new ReloadedState(registry, settings, LinenMessages.loadFromDisk());
    }

    private static void finishReload(CommandSourceStack source, ReloadedState reloaded, Throwable failure) {
        if (failure != null) {
            Linen.LOGGER.error("Linen reload failed", failure);
            CommandFeedback.send(source, LinenMessages.get("perf.reload.failed"));
            return;
        }
        LinenMessages.activate(reloaded.messages());
        int updatedSettings = FeatureBootstrap.applySettings(reloaded.settings());
        long pending = FeatureBootstrap.activeRegistry().countApplyChanges(reloaded.registry());
        CommandFeedback.send(source, LinenMessages.get("perf.reload.done", Map.of("pending", String.valueOf(pending), "settings", String.valueOf(updatedSettings))));
    }

    private record ReloadedState(FeatureRegistry registry, DecodedSettingValues settings, MessageCatalog messages) {
    }
}
