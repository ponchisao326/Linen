package com.victorgponce.linen.scheduler;

import com.victorgponce.linen.api.scheduler.ScheduledTask;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

// Paper patch 0843 Folia scheduler and owned region API
final class ServerThreadScheduler<L, E> {

    private final ReentrantLock lock = new ReentrantLock();
    private final EntityLifecycle<L, E> lifecycle;
    private final TickQueue<Void> globalTasks = new TickQueue<>();
    private final Map<L, TickQueue<Void>> regionTasks = new LinkedHashMap<>();
    private final Map<E, EntityTasks<E>> entityTasks = new IdentityHashMap<>();
    private final Set<EntityTasks<E>> entityOrder = new LinkedHashSet<>();
    private boolean closed;

    ServerThreadScheduler(EntityLifecycle<L, E> lifecycle) {
        this.lifecycle = lifecycle;
    }

    ScheduledTask scheduleGlobal(Consumer<ScheduledTask> body, TickTiming timing) {
        return this.enqueue(SchedulerTask.of("global", timing.period(), body), timing.delay(), () -> this.globalTasks);
    }

    ScheduledTask scheduleRegion(L level, Consumer<ScheduledTask> body, TickTiming timing) {
        Objects.requireNonNull(level, "level");
        return this.enqueue(SchedulerTask.of("region", timing.period(), body), timing.delay(), () -> this.regionTasks.computeIfAbsent(level, key -> new TickQueue<>()));
    }

    ScheduledTask scheduleEntity(E entity, BiConsumer<E, ScheduledTask> body, Consumer<E> retired, TickTiming timing) {
        Objects.requireNonNull(entity, "entity");
        return this.enqueue(new SchedulerTask<>("entity", timing.period(), body, retired), timing.delay(), () -> this.tasksOf(entity).queue);
    }

    void tick() {
        Batch<L, E> batch = this.advance();
        this.runAll(batch.global(), () -> this.globalTasks);
        for (RegionDue<L> due : batch.regions()) {
            this.runAll(due.tasks(), () -> this.regionTasks.get(due.level()));
        }
        for (EntityDue<E> due : batch.entities()) {
            this.runEntity(due.owner(), due.tasks());
        }
    }

    void entityLoaded(E entity) {
        this.markSuspended(entity, false);
    }

    void entityUnloaded(E entity) {
        this.markSuspended(entity, true);
    }

    void entityReplaced(E original, E replacement) {
        if (original == replacement) {
            return;
        }
        this.lock.lock();
        try {
            EntityTasks<E> owner = this.entityTasks.remove(original);
            if (owner == null) {
                return;
            }
            owner.entity = replacement;
            EntityTasks<E> existing = this.entityTasks.get(replacement);
            if (existing == null) {
                owner.suspended = false;
                this.entityTasks.put(replacement, owner);
                return;
            }
            owner.queue.moveInto(existing.queue);
            this.entityOrder.remove(owner);
        } finally {
            this.lock.unlock();
        }
    }

    void close() {
        List<SchedulerTask<?>> dropped = new ArrayList<>();
        this.lock.lock();
        try {
            this.closed = true;
            dropped.addAll(this.globalTasks.drain());
            this.regionTasks.values().forEach(queue -> dropped.addAll(queue.drain()));
            this.entityOrder.forEach(owner -> dropped.addAll(owner.queue.drain()));
            this.regionTasks.clear();
            this.entityTasks.clear();
            this.entityOrder.clear();
        } finally {
            this.lock.unlock();
        }
        dropped.forEach(SchedulerTask::cancel);
    }

    int trackedEntities() {
        this.lock.lock();
        try {
            return this.entityTasks.size();
        } finally {
            this.lock.unlock();
        }
    }

    private <T> ScheduledTask enqueue(SchedulerTask<T> task, long delay, Supplier<TickQueue<T>> target) {
        this.lock.lock();
        try {
            TickQueue<T> queue = this.closed ? null : target.get();
            if (queue != null) {
                queue.add(task, delay);
                return task;
            }
        } finally {
            this.lock.unlock();
        }
        task.cancel();
        return task;
    }

    private Batch<L, E> advance() {
        List<SchedulerTask<Void>> abandoned = new ArrayList<>();
        Batch<L, E> batch;
        this.lock.lock();
        try {
            if (this.closed) {
                return new Batch<>(List.of(), List.of(), List.of());
            }
            List<RegionDue<L>> regions = new ArrayList<>(this.regionTasks.size());
            Iterator<Map.Entry<L, TickQueue<Void>>> iterator = this.regionTasks.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<L, TickQueue<Void>> region = iterator.next();
                if (this.lifecycle.isLoaded(region.getKey())) {
                    regions.add(new RegionDue<>(region.getKey(), region.getValue().advance()));
                } else {
                    abandoned.addAll(region.getValue().drain());
                    iterator.remove();
                }
            }
            List<EntityDue<E>> entities = new ArrayList<>(this.entityOrder.size());
            for (EntityTasks<E> owner : this.entityOrder) {
                entities.add(new EntityDue<>(owner, owner.suspended ? List.of() : owner.queue.advance()));
            }
            batch = new Batch<>(this.globalTasks.advance(), regions, entities);
        } finally {
            this.lock.unlock();
        }
        abandoned.forEach(SchedulerTask::cancel);
        return batch;
    }

    private void runAll(List<SchedulerTask<Void>> tasks, Supplier<TickQueue<Void>> home) {
        for (SchedulerTask<Void> task : tasks) {
            if (task.execute(null)) {
                this.enqueue(task, task.period(), home);
            }
        }
    }

    private void runEntity(EntityTasks<E> owner, List<SchedulerTask<E>> due) {
        for (int index = 0; index < due.size(); index++) {
            E entity = owner.entity;
            if (this.isGone(entity)) {
                this.retire(owner, due.subList(index, due.size()));
                return;
            }
            SchedulerTask<E> task = due.get(index);
            if (task.execute(entity)) {
                this.enqueue(task, task.period(), () -> this.tasksOf(owner.entity).queue);
            }
        }
        if (this.isGone(owner.entity)) {
            this.retire(owner, List.of());
        } else {
            this.forgetIfIdle(owner);
        }
    }

    private boolean isGone(E entity) {
        return this.lifecycle.isRemoved(entity) || !this.lifecycle.isLoaded(this.lifecycle.levelOf(entity));
    }

    private void retire(EntityTasks<E> owner, List<SchedulerTask<E>> remaining) {
        List<SchedulerTask<E>> retiring = new ArrayList<>(remaining);
        E entity;
        this.lock.lock();
        try {
            entity = owner.entity;
            this.forget(owner);
            retiring.addAll(owner.queue.drain());
        } finally {
            this.lock.unlock();
        }
        for (SchedulerTask<E> task : retiring) {
            task.retire(entity);
        }
    }

    private void forgetIfIdle(EntityTasks<E> owner) {
        this.lock.lock();
        try {
            if (owner.queue.isEmpty()) {
                this.forget(owner);
            }
        } finally {
            this.lock.unlock();
        }
    }

    private void forget(EntityTasks<E> owner) {
        if (this.entityTasks.get(owner.entity) == owner) {
            this.entityTasks.remove(owner.entity);
        }
        this.entityOrder.remove(owner);
    }

    private EntityTasks<E> tasksOf(E entity) {
        EntityTasks<E> owner = this.entityTasks.get(entity);
        if (owner == null) {
            owner = new EntityTasks<>(entity);
            this.entityTasks.put(entity, owner);
            this.entityOrder.add(owner);
        }
        return owner;
    }

    private void markSuspended(E entity, boolean suspended) {
        this.lock.lock();
        try {
            EntityTasks<E> owner = this.entityTasks.get(entity);
            if (owner != null) {
                owner.suspended = suspended;
            }
        } finally {
            this.lock.unlock();
        }
    }

    private static final class EntityTasks<E> {

        private final TickQueue<E> queue = new TickQueue<>();
        private E entity;
        private boolean suspended;

        private EntityTasks(E entity) {
            this.entity = entity;
        }
    }

    private record RegionDue<L>(L level, List<SchedulerTask<Void>> tasks) {
    }

    private record EntityDue<E>(EntityTasks<E> owner, List<SchedulerTask<E>> tasks) {
    }

    private record Batch<L, E>(List<SchedulerTask<Void>> global, List<RegionDue<L>> regions, List<EntityDue<E>> entities) {
    }
}
