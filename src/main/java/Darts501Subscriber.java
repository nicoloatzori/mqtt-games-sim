import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementazione del subscriber per il gioco delle freccette tramite la classe astratta {@link Subscriber}.
 * @author Nicolò Atzori [20054617]
 */
public class Darts501Subscriber extends Subscriber {

    protected Darts501Subscriber(String brokerUrl) throws MqttException {
        super(brokerUrl);
    }

    // gestore della logica del gioco
    private final GameEngine engine = new GameEngine();
    // partite attive
    private final Map<String, MatchState> matches = new ConcurrentHashMap<>();

    /**
     * Costruzione del topic.
     * @return
     */
    @Override
    protected String buildTopicFilter() {
        return "darts/+/events";
    }

    /**
     * Operazioni da effettuare quando arriva un messaggio.
     * @param topic name of the topic on the message was published to
     * @param message the actual message.
     * @throws Exception
     */
    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        try{
            String payload = new String(message.getPayload());
            String[] parts = topic.split("/");
            if (parts.length < 3) {
                return;
            }
            String gameID = parts[1];

            JsonObject json = JsonParser.parseString(payload).getAsJsonObject();
            String eventType = json.has("eventType") && !json.get("eventType").isJsonNull() ? json.get("eventType").getAsString() : "";

            int point = 0;
            boolean isDouble = false;
            int numPlayers = 2;
            String segmentType = "";

            JsonObject data = json.has("data") && !json.get("data").isJsonNull() ? json.get("data").getAsJsonObject() : null;
            if (data != null) {
                point = data.has("point") && !data.get("point").isJsonNull() ? data.get("point").getAsInt() : 0;
                isDouble = data.has("isDouble") && !data.get("isDouble").isJsonNull() && data.get("isDouble").getAsBoolean();
                numPlayers = data.has("numPlayers") && !data.get("numPlayers").isJsonNull()? data.get("numPlayers").getAsInt() : 2;
                segmentType = data.has("segmentType") &&  !data.get("segmentType").isJsonNull() ? data.get("segmentType").getAsString() : "";
            }

            switch (eventType) {
                case "START": {
                    MatchState newMatch = new MatchState(gameID, numPlayers);
                    engine.startMatch(newMatch);
                    matches.put(gameID, newMatch);
                    break;
                }
                case "DART": {
                    MatchState state = matches.get(gameID);
                    if (state == null) {
                        return;
                    }

                    int actingPlayer = state.getCurrentPlayerIndex();
                    int dartNumberInTurn = state.getDartsInTurn() + 1;

                    engine.applyDart(state, point, isDouble);
                    logDartState(gameID, state, actingPlayer, point, isDouble, dartNumberInTurn);
                    state.recordDart(actingPlayer, segmentType);
                    if (state.getStatus() == MatchState.Status.FINISHED) {
                        System.out.println("[" + gameID + "] Partita terminata. Vincitore: G" + state.getWinnerIndex());
                        logStats(gameID, state);
                        publishFinished(gameID, state.getWinnerIndex());
                        matches.remove(gameID);
                    }

                    break;
                }
                case "CRASHED":
                    matches.remove(gameID);
                    break;

                case "FINISHED":
                    matches.remove(gameID);
                    break;
                default:
                    break;
            }
        }
        catch (Exception e) {
            System.err.println("Errore durante l'elaborazione del messaggio su " + topic + ": " + e.getMessage());
        }
    }

    /**
     * Pubblica l'evento di fine partita.
     * @param gameID
     * @param winnerIndex
     */
    private void publishFinished(String gameID, int winnerIndex) {
        try {
            String eventTopic = "darts/" + gameID + "/events";
            String payload = String.format("{\"eventType\": \"FINISHED\", \"data\": {\"winnerIndex\": %d}}", winnerIndex);
            MqttMessage msg = new MqttMessage(payload.getBytes());
            msg.setQos(1);
            mqttClient.publish(eventTopic, msg);
        } catch (MqttException e) {
            System.err.println("Errore pubblicazione FINISHED per " + gameID + ": " + e.getMessage());
        }
    }

    /**
     * Log del tiro.
     * @param gameID
     * @param state
     * @param actingPlayer
     * @param point
     * @param isDouble
     * @param dartNumberInTurn
     */
    private void logDartState(String gameID, MatchState state, int actingPlayer,
                              int point, boolean isDouble, int dartNumberInTurn) {
        int remainingScore = state.getScores()[actingPlayer];
        System.out.println("[" + gameID + "] G" + actingPlayer
                + " | Punteggio tiro: " + point + (isDouble ? " (DOPPIO)" : "")
                + " | Rimanenti: " + remainingScore
                + " | Freccetta: " + dartNumberInTurn + "/3"
                + " | Stato: " + state.getStatus());
    }

    /**
     * Stampa delle statistiche finali di una partita.
     * @param gameID identificatore del gioco.
     * @param state stato di una partita (in questo caso terminata).
     */
    private void logStats(String gameID, MatchState state) {
        int numPlayers = state.getNumPlayers();
        int[] thrown = state.getThrownDarts();
        int[] singles = state.getSingleCount();
        int[] doubles = state.getDoubleCount();
        int[] triples = state.getTripleCount();
        int[] outerBulls = state.getOuterBullseyeCount();
        int[] bulls = state.getBullseyeCount();
        int[] misses = state.getMissCount();
        int[] scores = state.getScores();

        System.out.println("*-*-*-*-*-*-*-*-*-*-* STATISTICHE PARTITA ["+gameID+"] *-*-*-*-*-*-*-*-*-*-*");
        for (int i = 0; i < numPlayers; i++) {
            System.out.println("[GIOCATORE "+ i +"]");
            System.out.println("Punteggio rimanente: " + scores[i]);
            System.out.println("Singoli: " + singles[i]);
            System.out.println("Doppi: " + doubles[i]);
            System.out.println("Tripli: " + triples[i]);
            System.out.println("Bullseye esterni: " + outerBulls[i]);
            System.out.println("Bullseye: " + bulls[i]);
            System.out.println("Bersaglio mancato: " + misses[i]);
            System.out.println("Freccette totali tirate: " + thrown[i]);
            System.out.printf("Precisione: %.2f%%%n", (1 - (float) misses[i]/thrown[i]) * 100.0);
        }
    }
}
