import java.util.Arrays;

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
}