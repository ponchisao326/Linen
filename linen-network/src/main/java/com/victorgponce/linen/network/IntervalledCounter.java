package com.victorgponce.linen.network;

// Paper patch 0009 MC Utils in IntervalledCounter
public final class IntervalledCounter {

    private static final int INITIAL_SIZE = 8;
    private static final double NANOS_TO_SECONDS = 1.0E-9;

    private final long interval;
    private long[] times;
    private long[] counts;
    private long minTime;
    private long sum;
    private int head;
    private int tail;

    public IntervalledCounter(long interval) {
        this.interval = interval;
        this.times = new long[INITIAL_SIZE];
        this.counts = new long[INITIAL_SIZE];
    }

    public long interval() {
        return this.interval;
    }

    public long sum() {
        return this.sum;
    }

    public double rate() {
        return (double) this.sum / ((double) this.interval * NANOS_TO_SECONDS);
    }

    public void updateAndAdd(long count, long currentTime) {
        this.updateCurrentTime(currentTime);
        this.addTime(currentTime, count);
    }

    private void updateCurrentTime(long currentTime) {
        long newSum = this.sum;
        int newHead = this.head;
        long newMinTime = currentTime - this.interval;
        while (newHead != this.tail && this.times[newHead] - newMinTime < 0) {
            newSum -= this.counts[newHead];
            this.counts[newHead] = 0;
            if (++newHead >= this.times.length) {
                newHead = 0;
            }
        }
        this.sum = newSum;
        this.head = newHead;
        this.minTime = newMinTime;
    }

    private void addTime(long currentTime, long count) {
        if (currentTime - this.minTime < 0) {
            return;
        }
        int nextTail = (this.tail + 1) % this.times.length;
        if (nextTail == this.head) {
            this.resize();
            nextTail = (this.tail + 1) % this.times.length;
        }
        this.times[this.tail] = currentTime;
        this.counts[this.tail] += count;
        this.sum += count;
        this.tail = nextTail;
    }

    private void resize() {
        long[] oldTimes = this.times;
        long[] oldCounts = this.counts;
        long[] newTimes = new long[oldTimes.length * 2];
        long[] newCounts = new long[oldCounts.length * 2];
        int oldHead = this.head;
        int oldTail = this.tail;
        int size = oldTail >= oldHead ? oldTail - oldHead : oldTail + (oldTimes.length - oldHead);
        if (oldTail >= oldHead) {
            System.arraycopy(oldTimes, oldHead, newTimes, 0, size);
            System.arraycopy(oldCounts, oldHead, newCounts, 0, size);
        } else {
            System.arraycopy(oldTimes, oldHead, newTimes, 0, oldTimes.length - oldHead);
            System.arraycopy(oldTimes, 0, newTimes, oldTimes.length - oldHead, oldTail);
            System.arraycopy(oldCounts, oldHead, newCounts, 0, oldCounts.length - oldHead);
            System.arraycopy(oldCounts, 0, newCounts, oldCounts.length - oldHead, oldTail);
        }
        this.times = newTimes;
        this.counts = newCounts;
        this.head = 0;
        this.tail = size;
    }
}
