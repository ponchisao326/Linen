package com.victorgponce.linen.scheduler;

interface EntityLifecycle<L, E> {

    boolean isRemoved(E entity);

    L levelOf(E entity);

    boolean isLoaded(L level);
}
