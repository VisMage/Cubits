package me.josh.cubits.minigame;

import me.josh.cubits.minigame.rally.RallyStats;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RallyStatsTest {

    @Test
    void gradeMultipliersMatchTheAgreedTable() {
        assertEquals(0.8, RallyStats.gradeMultiplier(0), 1e-9); // E
        assertEquals(0.9, RallyStats.gradeMultiplier(1), 1e-9); // D
        assertEquals(1.0, RallyStats.gradeMultiplier(2), 1e-9); // C
        assertEquals(1.1, RallyStats.gradeMultiplier(3), 1e-9); // B
        assertEquals(1.2, RallyStats.gradeMultiplier(4), 1e-9); // A
        assertEquals(1.3, RallyStats.gradeMultiplier(5), 1e-9); // S
        assertEquals(1.3, RallyStats.gradeMultiplier(9), 1e-9); // above S counts as S
    }

    @Test
    void workedExamplesForRun() {
        assertEquals(0.038, RallyStats.strength(10, 2) * RallyStats.RUN_SPEED_CAP, 0.001);
        assertEquals(0.192, RallyStats.strength(50, 2) * RallyStats.RUN_SPEED_CAP, 0.001);
        assertEquals(0.305, RallyStats.strength(99, 0) * RallyStats.RUN_SPEED_CAP, 0.001);
        assertEquals(0.495, RallyStats.strength(99, 5) * RallyStats.RUN_SPEED_CAP, 0.001);
    }

    @Test
    void extremeValuesNeverExceedTheCap() {
        assertTrue(RallyStats.strength(Integer.MAX_VALUE, Integer.MAX_VALUE) <= 1.0);
        assertTrue(RallyStats.strength(-5, -5) >= 0.0);
        assertEquals(1.0, RallyStats.strength(1000, 5), 1e-9);
    }
}
