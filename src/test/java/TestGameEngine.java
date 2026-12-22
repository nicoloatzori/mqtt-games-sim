import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestGameEngine {
    GameEngine engine = new GameEngine();

    @Test
    public void TestStartMatch() {
        MatchState ms = new MatchState("game-1");
        engine.startMatch(ms);
        assertEquals(MatchState.Status.IN_PROGRESS, ms.getStatus());
    }

    @Test
    public void TestApplyDartIllegalArgument() {
        MatchState ms = new MatchState("game-1");
        engine.startMatch(ms);
        assertThrows(IllegalArgumentException.class, () -> {engine.applyDart(ms, -20, true);});
        assertThrows(IllegalArgumentException.class, () -> {engine.applyDart(ms, 5, true);});
    }

    @Test
    public void TestApplyDartsIfGameNotStarted() {
        MatchState ms = new MatchState("game-1");
        engine.applyDart(ms, 16, true);
        assertEquals(MatchState.Status.WAITING, ms.getStatus());
        assertArrayEquals(new int[]{501, 501}, ms.getScores());
        assertEquals(0, ms.getCurrentPlayerIndex());
        assertEquals(0, ms.getDartsInTurn());
        assertEquals(-1, ms.getWinnerIndex());
    }

    @Test
    public void TestApplyDartsSingleDart() {
        MatchState ms = new MatchState("game-1");
        engine.startMatch(ms);

        engine.applyDart(ms, 20, false);

        assertArrayEquals(new int[]{481, 501}, ms.getScores());
        assertEquals(0, ms.getCurrentPlayerIndex());
        assertEquals(1, ms.getDartsInTurn());
        assertEquals(501, ms.getTurnStartScore());
    }

    @Test
    public void TestApplyDartAdvanceTurn() {
        MatchState ms = new MatchState("game-1");
        engine.startMatch(ms);

        assertEquals(0, ms.getDartsInTurn());

        engine.applyDart(ms, 50, true);
        assertEquals(1, ms.getDartsInTurn());
        engine.applyDart(ms, 50, true);
        assertEquals(2, ms.getDartsInTurn());
        engine.applyDart(ms, 50, true);

        assertArrayEquals(new int[]{351, 501}, ms.getScores());
        assertEquals(1, ms.getCurrentPlayerIndex());
        assertEquals(0, ms.getDartsInTurn());
        assertEquals(501, ms.getTurnStartScore());
    }

    @Test
    public void TestApplyDartBustOnNegativeScore() {
        MatchState ms = new MatchState("game-1");
        engine.startMatch(ms);
        ms.setCurrentScore(40);

        engine.applyDart(ms, 50, true);
        assertArrayEquals(new int[]{40, 501}, ms.getScores());
        assertEquals(1, ms.getCurrentPlayerIndex());
        assertEquals(0, ms.getDartsInTurn());
        assertEquals(501, ms.getTurnStartScore());
    }

    @Test
    public void TestApplyDartBustOnOnePointRemaining() {
        MatchState ms = new MatchState("game-1");
        engine.startMatch(ms);
        ms.setCurrentScore(2);

        engine.applyDart(ms, 1, false);
        assertArrayEquals(new int[]{2, 501}, ms.getScores());
        assertEquals(1, ms.getCurrentPlayerIndex());
        assertEquals(0, ms.getDartsInTurn());
        assertEquals(501, ms.getTurnStartScore());
    }

    @Test
    public void TestApplyDartBustOnZeroNoDouble() {
        MatchState ms = new MatchState("game-1");
        engine.startMatch(ms);
        ms.setCurrentScore(20);

        engine.applyDart(ms, 20, false);
        assertArrayEquals(new int[]{20, 501}, ms.getScores());
        assertEquals(1, ms.getCurrentPlayerIndex());
        assertEquals(0, ms.getDartsInTurn());
        assertEquals(501, ms.getTurnStartScore());
    }

    @Test
    public void TestApplyDartBustMidTurn() {
        MatchState ms = new MatchState("game-1");
        engine.startMatch(ms);
        ms.setCurrentScore(30);

        engine.applyDart(ms, 25, false);
        engine.applyDart(ms, 10, true);

        assertArrayEquals(new int[]{30, 501}, ms.getScores());
        assertEquals(1, ms.getCurrentPlayerIndex());
        assertEquals(0, ms.getDartsInTurn());
        assertEquals(501, ms.getTurnStartScore());
    }

    @Test
    public void TestApplyDartFinishGame() {
        MatchState ms = new MatchState("game-1");
        engine.startMatch(ms);
        ms.setCurrentScore(40);

        engine.applyDart(ms, 20, false);
        engine.applyDart(ms, 20, true);
        assertArrayEquals(new int[]{0, 501}, ms.getScores());
        assertEquals(0, ms.getCurrentPlayerIndex());
        assertEquals(2, ms.getDartsInTurn());
        assertEquals(40, ms.getTurnStartScore());
        assertEquals(0, ms.getWinnerIndex());
        assertEquals(MatchState.Status.FINISHED, ms.getStatus());
    }

    @Test
    public void TestApplyDartWithBullseye() {
        MatchState ms = new MatchState("game-1");
        engine.startMatch(ms);
        ms.setCurrentScore(50);

        engine.applyDart(ms, 50, true);
        assertArrayEquals(new int[]{0, 501}, ms.getScores());
        assertEquals(0, ms.getCurrentPlayerIndex());
        assertEquals(1, ms.getDartsInTurn());
        assertEquals(50, ms.getTurnStartScore());
        assertEquals(0, ms.getWinnerIndex());
        assertEquals(MatchState.Status.FINISHED, ms.getStatus());
    }
}
