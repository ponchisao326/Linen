package com.victorgponce.linen.scheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

// Paper patch 0843 Folia scheduler and owned region API
final class TickQueue<T> {

    private final TreeMap<Long, List<SchedulerTask<T>>> tasksByDeadline = new TreeMap<>();
    private long tick;

    void add(SchedulerTask<T> task, long delay) {
        this.tasksByDeadline.computeIfAbsent(this.tick + delay, deadline -> new ArrayList<>()).add(task);
    }

    List<SchedulerTask<T>> advance() {
        this.tick++;
        List<SchedulerTask<T>> due = this.tasksByDeadline.remove(this.tick);
        return due == null ? List.of() : due;
    }

    List<SchedulerTask<T>> drain() {
        List<SchedulerTask<T>> all = new ArrayList<>();
        this.tasksByDeadline.values().forEach(all::addAll);
        this.tasksByDeadline.clear();
        return all;
    }

    void moveInto(TickQueue<T> target) {
        this.tasksByDeadline.forEach((deadline, tasks) -> target.tasksByDeadline.computeIfAbsent(target.tick + deadline - this.tick, key -> new ArrayList<>()).addAll(tasks));
        this.tasksByDeadline.clear();
    }

    boolean isEmpty() {
        return this.tasksByDeadline.isEmpty();
    }
}
