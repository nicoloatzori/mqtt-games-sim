import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestMatchState {
    @Test
    public void testDefaultConstructor() {
        MatchState ms = new MatchState("game-1");
        assertEquals("game-1", ms.getGameID());
        assertEquals(2, ms.getNumPlayers());
        assertEquals(MatchState.Status.WAITING, ms.getStatus());
        assertEquals(0, ms.getCurrentPlayerIndex());
        assertEquals(501, ms.getScores()[0]);
        assertEquals(501, ms.getScores()[1]);
        assertEquals(-1, ms.getWinnerIndex());
        assertEquals(0, ms.getDartsInTurn());
    }

    @Test
    public void testConstructorIllegalArguments() {
        assertThrows(IllegalArgumentException.class, () -> new MatchState("game-1", 0));
        assertThrows(IllegalArgumentException.class, () -> new MatchState("game-1", -1));
    }

    @Test
    public void testRecordDart() {
        MatchState ms = new MatchState("game-1");
        ms.recordDart(0, "SINGLE");
        ms.recordDart(0, "DOUBLE");
        ms.recordDart(0, "TRIPLE");
        ms.recordDart(0, "OUTER_BULLSEYE");
        ms.recordDart(0, "MISS");

        assertEquals(5, ms.getThrownDarts()[0]);
        assertEquals(1, ms.getSingleCount()[0]);
        assertEquals(1, ms.getDoubleCount()[0]);
        assertEquals(1, ms.getTripleCount()[0]);
        assertEquals(0, ms.getBullseyeCount()[0]);
        assertEquals(1, ms.getOuterBullseyeCount()[0]);
        assertEquals(1, ms.getMissCount()[0]);

        ms.recordDart(1, "BULLSEYE");
        assertEquals(1, ms.getDoubleCount()[1]);
        assertEquals(1, ms.getBullseyeCount()[1]);

    }

    @Test
    void resetScores() {
        MatchState ms = new MatchState("game-1", 2);
        ms.setStatus(MatchState.Status.FINISHED);
        ms.setCurrentPlayerIndex(1);
        ms.setCurrentScore(120);
        ms.setTurnStartScore(180);
        ms.setDartsInTurn(2);
        ms.setWinnerIndex(1);
        ms.recordDart(0, "TRIPLE");
        ms.recordDart(1, "BULLSEYE");

        ms.resetScores(301);

        assertArrayEquals(new int[]{301, 301}, ms.getScores());
        assertEquals(0, ms.getCurrentPlayerIndex());
        assertEquals(301, ms.getTurnStartScore());
        assertEquals(0, ms.getDartsInTurn());
        assertEquals(-1, ms.getWinnerIndex());
        assertEquals(MatchState.Status.FINISHED, ms.getStatus());
        assertArrayEquals(new int[]{0, 0}, ms.getThrownDarts());
        assertArrayEquals(new int[]{0, 0}, ms.getSingleCount());
        assertArrayEquals(new int[]{0, 0}, ms.getDoubleCount());
        assertArrayEquals(new int[]{0, 0}, ms.getTripleCount());
        assertArrayEquals(new int[]{0, 0}, ms.getMissCount());
        assertArrayEquals(new int[]{0, 0}, ms.getOuterBullseyeCount());
        assertArrayEquals(new int[]{0, 0}, ms.getBullseyeCount());

        assertThrows(IllegalArgumentException.class, () -> ms.resetScores(-1));
        assertThrows(IllegalArgumentException.class, () -> ms.resetScores(0));
    }
}
