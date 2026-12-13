package sk.upjs.ics.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** reward 100, difficulty 2 -> par time 120 s. Hints are paid from the total score, so they do not appear here. */
class ScoreCalculatorTest {

    @Test
    void fullRewardWithinParTime() {
        assertEquals(100, ScoreCalculator.calculate(100, 2, 0, false));
        assertEquals(100, ScoreCalculator.calculate(100, 2, 100, false));
        assertEquals(100, ScoreCalculator.calculate(100, 2, 120, false));          // the boundary itself is still full
    }

    @Test
    void rewardFallsLinearlyAfterParTimeDownToHalf() {
        assertEquals(75, ScoreCalculator.calculate(100, 2, 240, false));
        assertEquals(50, ScoreCalculator.calculate(100, 2, 360, false));
        assertEquals(50, ScoreCalculator.calculate(100, 2, 100_000, false));       // never below 50 %
    }

    @Test
    void alreadySolvedChallengeGivesNothing() {
        assertEquals(0, ScoreCalculator.calculate(100, 2, 1, true));
    }

    @Test
    void zeroRewardGivesZero() {
        assertEquals(0, ScoreCalculator.calculate(0, 3, 10, false));
    }

    @Test
    void parTimeGrowsWithDifficulty() {
        assertEquals(60, ScoreCalculator.parSeconds(1));
        assertEquals(300, ScoreCalculator.parSeconds(5));
        assertEquals(60, ScoreCalculator.parSeconds(0));                           // defensive: at least level 1
        assertEquals(100, ScoreCalculator.calculate(100, 5, 300, false));
    }

    @Test
    void roundsToWholePoints() {
        assertEquals(88, ScoreCalculator.calculate(117, 1, 120, false));           // factor 0.75: 117 * 0.75 = 87.75
    }
}
