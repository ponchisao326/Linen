package com.victorgponce.linen.threading;

public enum ThreadCheck {

    SET_BLOCK("ServerLevel setBlock"),
    SET_BLOCK_STATE("LevelChunk setBlockState"),
    CHUNK_LOAD("ServerChunkCache getChunk with load"),
    ENTITY_ADD("entity add"),
    ENTITY_REMOVE("entity remove"),
    SCHEDULE_TICK("scheduled tick"),
    NEIGHBOR_UPDATE("neighbour update");

    private final String operation;

    ThreadCheck(String operation) {
        this.operation = operation;
    }

    public String operation() {
        return this.operation;
    }
}
