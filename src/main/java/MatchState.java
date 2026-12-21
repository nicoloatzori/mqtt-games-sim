import java.util.Arrays;
import java.util.Objects;

/**
 * Classe per gestire lo stato di una partita.
 * @author Nicolò Atzori [20054617]
 */
public class MatchState {
    // stati della partita
    public enum Status {
        WAITING,
        IN_PROGRESS,
        FINISHED
    }

    // identificatore del gioco
    private final String gameID;

    // numero di giocatori
    private final int numPlayers;

    // array di punteggi
    private final int[] scores;

    // indice giocatore attuale
    private int currentPlayerIndex = 0;

    // punteggio di inizio turno (default = 501)
    private int turnStartScore = 501;

    // numero di lancio durante il turno (da 1 a 3 = 0 a 2)
    private int dartsInTurn = 0;

    // stato della partita
    private Status status = Status.WAITING;

    // indice del vincitore
    private int winnerIndex = -1;

    // numero di singoli effettuati da ogni giocatore
    private int[] singleCount;

    // numero di lanci per ogni giocatore
    private int[] thrownDarts;

    // numero di volte in cui viene mancato il bersaglio per ogni giocatore
    private int[] missCount;

    // numero di doppi effettuato da ogni giocatore (il bullseye conta anche come doppio!)
    private int[]  doubleCount;

    // numero di tripli effettuato da ogni giocatore
    private int[]  tripleCount;

    // numero di bersagli esterni colpiti per ogni giocatore
    private int[] outerBullseyeCount;

    // numero di centri perfetti ottenuti
    private int[] bullseyeCount;


    /**
     * Costruttore con numPlayers = 2.
     * @param gameID
     */
    public MatchState(String gameID) {
        this(gameID, 2);
    }

    /**
     * Costruttore con scelta del numero di giocatori.
     * @param gameID identificatore del gioco.
     * @param numPlayers numero di giocatori.
     */
    public MatchState(String gameID, int numPlayers) {
        if (numPlayers < 1) {
            throw new IllegalArgumentException("numPlayers deve essere almeno 1");
        }
        this.gameID = gameID;
        this.numPlayers = numPlayers;
        this.scores = new int[numPlayers];
        Arrays.fill(this.scores, 501);
        this.thrownDarts = new int[numPlayers];
        this.missCount = new int[numPlayers];
        this.doubleCount = new int[numPlayers];
        this.tripleCount = new int[numPlayers];
        this.bullseyeCount = new int[numPlayers];
        this.outerBullseyeCount = new int[numPlayers];
        this.singleCount = new int[numPlayers];
    }

    public String getGameID() {
        return gameID;
    }

    public int getNumPlayers() {
        return numPlayers;
    }

    public int[] getScores() {
        return scores;
    }

    public int getCurrentScore() {
        return scores[currentPlayerIndex];
    }

    public void setCurrentScore(int score) {
        scores[currentPlayerIndex] = score;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    public int getTurnStartScore() {
        return turnStartScore;
    }

    public void setTurnStartScore(int turnStartScore) {
        this.turnStartScore = turnStartScore;
    }

    public int getDartsInTurn() {
        return dartsInTurn;
    }

    public void setDartsInTurn(int dartsInTurn) {
        this.dartsInTurn = dartsInTurn;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public int getWinnerIndex() {
        return winnerIndex;
    }

    public void setWinnerIndex(int winnerIndex) {
        this.winnerIndex = winnerIndex;
    }

    public int[] getThrownDarts() {
        return thrownDarts;
    } 

    public void setThrownDarts(int[] thrownDarts) {
        this.thrownDarts = thrownDarts;
    }

    public int[] getMissCount() {
        return missCount;
    }

    public void setMissCount(int[] missCount) {
        this.missCount = missCount;
    }

    public int[] getDoubleCount() {
        return doubleCount;
    }

    public void setDoubleCount(int[] doubleCount) {
        this.doubleCount = doubleCount;
    }

    public int[] getTripleCount() {
        return tripleCount;
    }

    public void setTripleCount(int[] tripleCount) {
        this.tripleCount = tripleCount;
    }

    public int[] getBullseyeCount() {
        return bullseyeCount;
    }

    public void setBullseyeCount(int[] bullseyeCount) {
        this.bullseyeCount = bullseyeCount;
    }

    public int[] getSingleCount() {
        return singleCount;
    }

    public void setSingleCount(int[] singleCount) {
        this.singleCount = singleCount;
    }

    public int[] getOuterBullseyeCount() {
        return outerBullseyeCount;
    }

    public void setOuterBullseyeCount(int[] outerBullseyeCount) {
        this.outerBullseyeCount = outerBullseyeCount;
    }

    /**
     * Reset dei punteggi.
     * @param startingScore punteggi iniziali.
     */
    public void resetScores(int startingScore) {
        Arrays.fill(this.scores, startingScore);
        this.currentPlayerIndex = 0;
        this.turnStartScore = startingScore;
        this.dartsInTurn = 0;
        this.winnerIndex = -1;
    }

    public void recordDart(int playerIndex, String segmentType) {
        Objects.checkIndex(playerIndex, numPlayers);
        thrownDarts[playerIndex]++;
        switch (segmentType) {
            case "DOUBLE" -> this.doubleCount[playerIndex]++;
            case "TRIPLE" -> this.tripleCount[playerIndex]++;
            case "BULLSEYE" -> {
                this.bullseyeCount[playerIndex]++;
                this.doubleCount[playerIndex]++;
            }
            case "MISS" -> this.missCount[playerIndex]++;
            case "SINGLE" -> this.singleCount[playerIndex]++;
            case "OUTER_BULLSEYE" -> this.outerBullseyeCount[playerIndex]++;
            default -> {}
        }
    }
}