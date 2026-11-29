package com.victorgponce.linen.io;

public interface SaveTracked {

    long linen$lastSaveTick();

    void linen$markSaved(long tick);
}
