package com.victorgponce.linen.threading;

import java.util.OptionalLong;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.LongSupplier;

public final class CallSiteLimiter {

    private final int maxSites;
    private final LongSupplier nanoClock;
    private final ConcurrentMap<String, SiteWindow> sites = new ConcurrentHashMap<>();

    public CallSiteLimiter(int maxSites, LongSupplier nanoClock) {
        if (maxSites < 1) {
            throw new IllegalArgumentException("maxSites must be positive");
        }
        this.maxSites = maxSites;
        this.nanoClock = nanoClock;
    }

    public OptionalLong admit(String site, long intervalNanos) {
        SiteWindow window = this.sites.get(site);
        if (window == null) {
            if (this.sites.size() >= this.maxSites) {
                this.sites.clear();
            }
            window = this.sites.computeIfAbsent(site, key -> new SiteWindow());
        }
        return window.admit(this.nanoClock.getAsLong(), intervalNanos);
    }

    public int trackedSites() {
        return this.sites.size();
    }

    private static final class SiteWindow {

        private boolean reported;
        private long lastReport;
        private long suppressed;

        synchronized OptionalLong admit(long now, long intervalNanos) {
            if (this.reported && now - this.lastReport < intervalNanos) {
                this.suppressed++;
                return OptionalLong.empty();
            }
            long skipped = this.suppressed;
            this.reported = true;
            this.lastReport = now;
            this.suppressed = 0;
            return OptionalLong.of(skipped);
        }
    }
}
