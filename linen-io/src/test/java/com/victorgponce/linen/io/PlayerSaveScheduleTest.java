package com.victorgponce.linen.io;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerSaveScheduleTest {

    private record Player(int id, long lastSave) {
    }

    @Test
    void savesOnlyPlayersWhoseIntervalElapsedInListOrder() {
        List<Player> players = List.of(new Player(0, 100), new Player(1, 0), new Player(2, 6000), new Player(3, 1));

        List<Player> due = PlayerSaveSchedule.due(players, Player::lastSave, 6001);

        assertEquals(List.of(players.get(1)), due);
    }

    @Test
    void spreadsAFullServerOverAFewHundredTicks() {
        List<Player> players = new ArrayList<>();
        LongStream.range(0, 1000).forEach(id -> players.add(new Player((int) id, 0)));

        List<Player> due = PlayerSaveSchedule.due(players, Player::lastSave, PlayerSaveSchedule.INTERVAL_TICKS);

        assertEquals(4, due.size());
        assertEquals(players.subList(0, 4), due);
        assertTrue(PlayerSaveSchedule.due(List.of(new Player(0, 0)), Player::lastSave, 10).isEmpty());
    }
}
