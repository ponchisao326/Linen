package com.victorgponce.linen.entities;

// Paper patch 0990 Entity Activation Range 2.0
public final class WakeUpBudget {

    private final Pool animals = new Pool();
    private final Pool monsters = new Pool();
    private final Pool villagers = new Pool();
    private final Pool flyingMonsters = new Pool();

    public void refill(ActivationSettings settings) {
        this.animals.refill(settings.animalWakeUp());
        this.villagers.refill(settings.villagerWakeUp());
        this.monsters.refill(settings.monsterWakeUp());
        this.flyingMonsters.refill(settings.flyingMonsterWakeUp());
    }

    public int wake(ActivationType type, long inactiveFor, ActivationSettings settings) {
        return switch (type) {
            case VILLAGER -> this.villagers.wake(inactiveFor, settings.villagerWakeUp());
            case ANIMAL -> this.animals.wake(inactiveFor, settings.animalWakeUp());
            case FLYING_MONSTER -> this.flyingMonsters.wake(inactiveFor, settings.flyingMonsterWakeUp());
            case MONSTER, RAIDER -> this.monsters.wake(inactiveFor, settings.monsterWakeUp());
            case WATER, MISC -> ActivationRules.NO_IMMUNITY;
        };
    }

    private static final class Pool {

        private int remaining;

        void refill(ActivationSettings.WakeUp wakeUp) {
            this.remaining = Math.min(this.remaining + 1, wakeUp.maxPerTick());
        }

        int wake(long inactiveFor, ActivationSettings.WakeUp wakeUp) {
            if (inactiveFor > wakeUp.every() && this.remaining > 0) {
                this.remaining--;
                return wakeUp.duration();
            }
            return ActivationRules.NO_IMMUNITY;
        }
    }
}
