package com.victorgponce.linen.scheduler;

final class FakeEntity {

    private final String name;
    String level;
    boolean removed;

    FakeEntity(String name, String level) {
        this.name = name;
        this.level = level;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
