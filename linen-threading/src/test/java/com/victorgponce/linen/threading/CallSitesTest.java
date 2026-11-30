package com.victorgponce.linen.threading;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CallSitesTest {

    @Test
    void picksTheFirstFrameOutsideMinecraftAndTheJdk() {
        List<StackTraceElement> frames = List.of(
                frame("net.minecraft.world.level.Level", "setBlock", 10),
                frame("net.minecraft.world.level.Level", "setBlock", 9),
                frame("com.example.mod.AsyncBuilder", "lambda$place$0", 42),
                frame("java.util.concurrent.ForkJoinTask", "doExec", 387));
        assertEquals("com.example.mod.AsyncBuilder.lambda$place$0:42", CallSites.callSite(frames));
    }

    @Test
    void treatsMixinHandlersMergedIntoMinecraftAsTheCallSite() {
        List<StackTraceElement> frames = List.of(
                frame("net.minecraft.world.level.Level", "setBlock", 10),
                frame("net.minecraft.server.level.ServerLevel", "handler$zza000$othermod$onTick", 77),
                frame("net.minecraft.server.level.ServerLevel", "lambda$tick$3", 300));
        assertEquals("net.minecraft.server.level.ServerLevel.handler$zza000$othermod$onTick:77", CallSites.callSite(frames));
    }

    @Test
    void fallsBackToTheFirstCallerOutsideTheCheckedClass() {
        List<StackTraceElement> frames = List.of(
                frame("net.minecraft.world.level.chunk.LevelChunk", "setBlockState", 5),
                frame("net.minecraft.world.level.Level", "setBlock", 10),
                frame("java.lang.Thread", "run", 1583));
        assertEquals("net.minecraft.world.level.Level.setBlock:10", CallSites.callSite(frames));
        assertEquals("net.minecraft.world.level.Level.setBlock:10", CallSites.callSite(List.of(frame("net.minecraft.world.level.Level", "setBlock", 10))));
        assertEquals("unknown", CallSites.callSite(List.of()));
    }

    private static StackTraceElement frame(String className, String method, int line) {
        return new StackTraceElement(className, method, null, line);
    }
}
