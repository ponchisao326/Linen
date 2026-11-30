package com.victorgponce.linen.threading;

import java.util.List;

public final class CallSites {

    private static final List<String> PLATFORM_PACKAGES = List.of("net.minecraft.", "com.mojang.", "java.", "jdk.", "sun.");
    private static final String LAMBDA_PREFIX = "lambda$";
    private static final char SYNTHETIC_MARKER = '$';
    private static final String UNKNOWN = "unknown";

    private CallSites() {
    }

    public static String callSite(List<StackTraceElement> frames) {
        if (frames.isEmpty()) {
            return UNKNOWN;
        }
        for (StackTraceElement frame : frames) {
            if (!isPlatformFrame(frame)) {
                return describe(frame);
            }
        }
        String guardedClass = frames.getFirst().getClassName();
        for (StackTraceElement frame : frames) {
            if (!frame.getClassName().equals(guardedClass)) {
                return describe(frame);
            }
        }
        return describe(frames.getFirst());
    }

    private static boolean isPlatformFrame(StackTraceElement frame) {
        String method = frame.getMethodName();
        boolean mergedFromMixin = method.indexOf(SYNTHETIC_MARKER) >= 0 && !method.startsWith(LAMBDA_PREFIX);
        return !mergedFromMixin && PLATFORM_PACKAGES.stream().anyMatch(frame.getClassName()::startsWith);
    }

    private static String describe(StackTraceElement frame) {
        return frame.getClassName() + "." + frame.getMethodName() + ":" + frame.getLineNumber();
    }
}
