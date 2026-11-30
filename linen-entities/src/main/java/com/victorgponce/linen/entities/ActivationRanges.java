package com.victorgponce.linen.entities;

public record ActivationRanges(int animals, int monsters, int raiders, int misc, int water, int villagers, int flyingMonsters) {

    private static final int SECTION_SHIFT = 4;
    private static final int SIMULATION_EDGE = 8;

    public int of(ActivationType type) {
        return switch (type) {
            case ANIMAL -> this.animals;
            case MONSTER -> this.monsters;
            case RAIDER -> this.raiders;
            case MISC -> this.misc;
            case WATER -> this.water;
            case VILLAGER -> this.villagers;
            case FLYING_MONSTER -> this.flyingMonsters;
        };
    }

    public int reach(int simulationDistance) {
        int widest = Math.max(Math.max(Math.max(this.animals, this.monsters), Math.max(this.raiders, this.misc)), Math.max(Math.max(this.water, this.villagers), this.flyingMonsters));
        return Math.min((simulationDistance << SECTION_SHIFT) - SIMULATION_EDGE, widest);
    }
}
