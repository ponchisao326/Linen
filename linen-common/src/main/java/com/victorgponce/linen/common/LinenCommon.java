package com.victorgponce.linen.common;

import com.victorgponce.linen.common.advisor.StartupAdvice;
import com.victorgponce.linen.common.command.PerfCommand;
import com.victorgponce.linen.common.concurrent.LinenExecutors;
import com.victorgponce.linen.common.config.LinenConfigCodec;
import com.victorgponce.linen.common.config.LinenFiles;
import com.victorgponce.linen.common.config.YamlRead;
import com.victorgponce.linen.common.feature.FeatureBootstrap;
import com.victorgponce.linen.common.feature.RuntimeFeatures;
import com.victorgponce.linen.common.message.LinenMessages;
import com.victorgponce.linen.common.message.MessageCatalog;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class LinenCommon implements ModInitializer {

    private static final String STARTUP_EXECUTOR = "startup";

    @Override
    public void onInitialize() {
        FeatureBootstrap.activeRegistry();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> PerfCommand.register(dispatcher));
        ServerLifecycleEvents.SERVER_STARTING.register(LinenCommon::prepareFiles);
        RuntimeFeatures.installApplied(List.of(new StartupAdvice()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> LinenExecutors.shutdownAll());
        if (Linen.DEBUG) {
            ServerLifecycleEvents.SERVER_STARTED.register(server -> auditMixins());
        }
    }

    private static void auditMixins() {
        Linen.LOGGER.info("Linen debug auditing every mixin target");
        MixinEnvironment.getCurrentEnvironment().audit();
        Linen.LOGGER.info("Linen debug mixin audit finished");
    }

    private static void prepareFiles(MinecraftServer server) {
        CompletableFuture.supplyAsync(LinenCommon::writeConfigDefaultsAndLoadMessages, LinenExecutors.virtual(STARTUP_EXECUTOR))
                .whenComplete((messages, failure) -> {
                    if (failure != null) {
                        Linen.LOGGER.error("Could not prepare Linen files", failure);
                        return;
                    }
                    server.execute(() -> LinenMessages.activate(messages));
                });
    }

    private static MessageCatalog writeConfigDefaultsAndLoadMessages() {
        YamlRead config = LinenFiles.readYaml(LinenFiles.CONFIG_FILE);
        if (config.canBeRewritten()) {
            LinenFiles.writeYaml(LinenFiles.CONFIG_FILE, LinenConfigCodec.withDefaults(config.content(), FeatureBootstrap.activeRegistry().features()));
        }
        return LinenMessages.loadFromDisk();
    }
}
