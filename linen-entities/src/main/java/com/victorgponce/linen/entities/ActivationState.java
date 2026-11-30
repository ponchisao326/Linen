package com.victorgponce.linen.entities;

public final class ActivationState {

    public static final long NEVER = Integer.MIN_VALUE;

    private ActivationType type;
    private boolean exempt;
    private boolean nonVanilla;
    private long activatedTick = NEVER;
    private long immunityTick = NEVER;
    private boolean temporarilyActive;
    private boolean inactiveAiStep;
    private int inactiveGoalTicks;

    public boolean classified() {
        return this.type != null;
    }

    public void classify(ActivationType activationType, boolean alwaysExempt, boolean fromMod) {
        this.type = activationType;
        this.exempt = alwaysExempt;
        this.nonVanilla = fromMod;
    }

    public ActivationType type() {
        return this.type;
    }

    public boolean exempt() {
        return this.exempt;
    }

    public boolean nonVanilla() {
        return this.nonVanilla;
    }

    public long activatedTick() {
        return this.activatedTick;
    }

    public void setActivatedTick(long tick) {
        this.activatedTick = tick;
    }

    public long immunityTick() {
        return this.immunityTick;
    }

    public void immunizeUntil(long tick) {
        this.activatedTick = Math.max(this.activatedTick, tick);
        this.immunityTick = Math.max(this.immunityTick, tick);
    }

    public boolean temporarilyActive() {
        return this.temporarilyActive;
    }

    public void setTemporarilyActive(boolean active) {
        this.temporarilyActive = active;
    }

    public boolean inactiveAiStep() {
        return this.inactiveAiStep;
    }

    public void setInactiveAiStep(boolean inactive) {
        this.inactiveAiStep = inactive;
    }

    public int nextInactiveGoalTick() {
        return ++this.inactiveGoalTicks;
    }
}
