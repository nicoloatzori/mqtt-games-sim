import java.util.Arrays;
import java.util.Objects;

/**
 * Classe per la gestione dello stato di una partita.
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
    private final int[] singleCount;

    // numero di lanci per ogni giocatore
    private final int[] thrownDarts;

    // numero di volte in cui viene mancato il bersaglio per ogni giocatore
    private final int[] missCount;

    // numero di doppi effettuato da ogni giocatore (il bullseye conta anche come doppio!)
    private final int[]  doubleCount;

    // numero di tripli effettuato da ogni giocatore
    private final int[]  tripleCount;

    // numero di bersagli esterni colpiti per ogni giocatore
    private final int[] outerBullseyeCount;

    // numero di centri perfetti ottenuti
    private final int[] bullseyeCount;


    /**
     * Costruttore con numPlayers = 2.
     * @param gameID identificatore di un gioco.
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

    public int[] getMissCount() {
        return missCount;
    }

    public int[] getDoubleCount() {
        return doubleCount;
    }

    public int[] getTripleCount() {
        return tripleCount;
    }

    public int[] getBullseyeCount() {
        return bullseyeCount;
    }

    public int[] getSingleCount() {
        return singleCount;
    }

    public int[] getOuterBullseyeCount() {
        return outerBullseyeCount;
    }

    /**
     * Reset dei punteggi.
     * @param startingScore punteggi iniziali (generalmente 501).
     */
    public void resetScores(int startingScore) {
        if (startingScore <= 0) {
            throw new IllegalArgumentException("startingScore deve essere positivo");
        }
        Arrays.fill(this.scores, startingScore);
        this.currentPlayerIndex = 0;
        this.turnStartScore = startingScore;
        this.dartsInTurn = 0;
        this.winnerIndex = -1;
        Arrays.fill(this.thrownDarts, 0);
        Arrays.fill(this.singleCount, 0);
        Arrays.fill(this.doubleCount, 0);
        Arrays.fill(this.tripleCount, 0);
        Arrays.fill(this.missCount, 0);
        Arrays.fill(this.outerBullseyeCount, 0);
        Arrays.fill(this.bullseyeCount, 0);
    }

    /**
     * Contatore dei tipi di punteggio effettuati.
     * Valori validi:
     *  - SINGLE<br>
     *  - DOUBLE<br>
     *  - TRIPLE<br>
     *  - OUTER_BULLSEYE<br>
     *  - BULLSEYE<br>
     *  - MISS
     * @param playerIndex giocatore che ha lanciato la freccetta.
     * @param segmentType tipo di segmento colpito.
     */
    public void recordDart(int playerIndex, String segmentType) {
        Objects.checkIndex(playerIndex, numPlayers);
        thrownDarts[playerIndex]++;
        switch (segmentType) {
            case "SINGLE" -> this.singleCount[playerIndex]++;
            case "DOUBLE" -> this.doubleCount[playerIndex]++;
            case "TRIPLE" -> this.tripleCount[playerIndex]++;
            case "OUTER_BULLSEYE" -> this.outerBullseyeCount[playerIndex]++;
            case "BULLSEYE" -> {
                this.bullseyeCount[playerIndex]++;
                this.doubleCount[playerIndex]++;
            }
            case "MISS" -> this.missCount[playerIndex]++;
            default -> {}
        }
    }
}