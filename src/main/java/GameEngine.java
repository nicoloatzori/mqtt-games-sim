/**
 * Classe per la gestione delle partite.
 */
public class GameEngine {
    /**
     * Avvio di una partita.
     * @param state stato di una partita.
     */
    public void startMatch(MatchState state) {
        state.resetScores(501);
        state.setStatus(MatchState.Status.IN_PROGRESS);
    }

    /**
     * Definizione di operazioni da eseguire per ogni freccette che colpisce il bersaglio.
     * Scarta automaticamente punteggi negativi o doppi dispari.
     * Gestisce i bust e i cambi di turno tra i giocatori.
     * @param state stato della partita.
     * @param point punti effettuati.
     * @param isDouble flag per controllare se sia stato eseguito un doppio.
     */
    public void applyDart(MatchState state, int point, boolean isDouble) {
        if (state.getStatus() != MatchState.Status.IN_PROGRESS) {
            return;
        }

        if (point < 0 || (point%2!=0 &&isDouble)) throw new IllegalArgumentException("point < 0");

        // se è la prima freccetta del turno, memorizziamo localmente il punteggio di inizio turno
        // questo passaggio è necessario in caso di bust, dove è necessario tornare al punteggio di inizio turno.
        if (state.getDartsInTurn() == 0) {
            state.setTurnStartScore(state.getCurrentScore());
        }

        int turnStart = state.getTurnStartScore();

        // punteggio parziale
        int candidateScore = state.getCurrentScore() - point;
        // prossima freccetta
        int nextDartCount = state.getDartsInTurn() + 1;

        boolean isBust = candidateScore < 0
                || candidateScore == 1
                || (candidateScore == 0 && !isDouble);

        // se fa bust il punteggio torna a quello precedente e il turno passa all'avversario
        if (isBust) {
            state.setCurrentScore(turnStart);
            advanceTurn(state);
            return;
        }

        state.setCurrentScore(candidateScore);

        // se il punteggio è arrivato a 0 tramite un doppio la partita può concludere
        if (candidateScore == 0 && isDouble) {
            state.setDartsInTurn(nextDartCount);
            state.setWinnerIndex(state.getCurrentPlayerIndex());
            state.setStatus(MatchState.Status.FINISHED);
            return;
        }

        // se il punteggio è arrivato a 3 è il turno del prossimo giocatore
        if (nextDartCount >= 3) {
            advanceTurn(state);
        } else {
            state.setDartsInTurn(nextDartCount);
        }
    }

    /**
     * Gestione dell'avanzamento del turno
     * @param state stato della partita in corso.
     */
    private void advanceTurn(MatchState state) {
        int nextPlayer = (state.getCurrentPlayerIndex() + 1) % state.getNumPlayers();
        state.setCurrentPlayerIndex(nextPlayer);
        state.setDartsInTurn(0);
        state.setTurnStartScore(state.getCurrentScore());
    }
}
