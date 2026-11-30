package com.victorgponce.linen.common;

import com.victorgponce.linen.common.feature.MixinTargets;

import java.util.List;

public final class LinenMixinAudit {

    private LinenMixinAudit() {
    }

    public static void run() {
        List<String> targets = MixinTargets.LINEN.sorted();
        int failed = 0;
        for (String target : targets) {
            try {
                Class.forName(target, false, LinenMixinAudit.class.getClassLoader());
            } catch (Throwable failure) {
                if (failure instanceof VirtualMachineError fatal) {
                    throw fatal;
                }
                failed++;
                Linen.LOGGER.error("Linen debug could not load the mixin target {}", target, failure);
            }
        }
        Linen.LOGGER.info("Linen debug loaded {} Linen mixin targets, {} failed", targets.size(), failed);
    }
}
