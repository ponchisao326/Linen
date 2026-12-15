package com.victorgponce.linen.ticks;

public interface SleepingHopper {

    HopperSleepState linen$sleepState();

    void linen$setSleepState(HopperSleepState state);

    long linen$retryAt();

    void linen$setRetryAt(long gameTime);
}
