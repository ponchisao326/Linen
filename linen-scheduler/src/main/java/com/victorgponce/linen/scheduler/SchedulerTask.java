package com.victorgponce.linen.scheduler;

import com.victorgponce.linen.api.scheduler.ScheduledTask;
import com.victorgponce.linen.api.scheduler.TaskState;
import com.victorgponce.linen.common.Linen;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

// Paper patch 0843 Folia scheduler and owned region API
class SchedulerTask<T> implements ScheduledTask {

    private final AtomicReference<TaskState> state = new AtomicReference<>(TaskState.SCHEDULED);
    private final String kind;
    private final long period;
    private BiConsumer<T, ScheduledTask> body;
    private Consumer<T> retired;

    SchedulerTask(String kind, long period, BiConsumer<T, ScheduledTask> body, Consumer<T> retired) {
        this.kind = kind;
        this.period = period;
        this.body = Objects.requireNonNull(body, "task");
        this.retired = retired;
    }

    static SchedulerTask<Void> of(String kind, long period, Consumer<ScheduledTask> body) {
        Objects.requireNonNull(body, "task");
        return new SchedulerTask<>(kind, period, (target, task) -> body.accept(task), null);
    }

    long period() {
        return this.period;
    }

    @Override
    public TaskState state() {
        return this.state.get();
    }

    @Override
    public boolean cancel() {
        while (true) {
            TaskState current = this.state.get();
            if (current == TaskState.SCHEDULED) {
                if (this.state.compareAndSet(current, TaskState.CANCELLED)) {
                    this.release();
                    this.cancelled();
                    return true;
                }
            } else if (current == TaskState.RUNNING && this.period > 0) {
                if (this.state.compareAndSet(current, TaskState.CANCELLED)) {
                    return true;
                }
            } else {
                return false;
            }
        }
    }

    boolean execute(T target) {
        if (!this.state.compareAndSet(TaskState.SCHEDULED, TaskState.RUNNING)) {
            return false;
        }
        try {
            this.body.accept(target, this);
        } catch (Throwable failure) {
            Linen.LOGGER.warn("Linen scheduler {} task failed", this.kind, failure);
        }
        if (this.period > 0 && this.state.compareAndSet(TaskState.RUNNING, TaskState.SCHEDULED)) {
            return true;
        }
        this.state.compareAndSet(TaskState.RUNNING, TaskState.FINISHED);
        this.release();
        return false;
    }

    void retire(T target) {
        if (!this.state.compareAndSet(TaskState.SCHEDULED, TaskState.RETIRED)) {
            return;
        }
        Consumer<T> callback = this.retired;
        this.release();
        if (callback == null) {
            return;
        }
        try {
            callback.accept(target);
        } catch (Throwable failure) {
            Linen.LOGGER.warn("Linen scheduler {} retired callback failed", this.kind, failure);
        }
    }

    protected void cancelled() {
    }

    private void release() {
        this.body = null;
        this.retired = null;
    }
}
