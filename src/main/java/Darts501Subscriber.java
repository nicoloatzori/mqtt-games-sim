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

    /*
    // partite terminate
    private final Set<String> finishedMatches = ConcurrentHashMap.newKeySet();
     */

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

            JsonObject data = json.has("data") && !json.get("data").isJsonNull() ? json.get("data").getAsJsonObject() : null;
            if (data != null) {
                point = data.has("point") && !data.get("point").isJsonNull() ? data.get("point").getAsInt() : 0;
                isDouble = data.has("isDouble") && !data.get("isDouble").isJsonNull() && data.get("isDouble").getAsBoolean();
                numPlayers = data.has("numPlayers") && !data.get("numPlayers").isJsonNull()? data.get("numPlayers").getAsInt() : 2;
            }

            switch (eventType) {
                case "START": {
                    MatchState newMatch = new MatchState(gameID, numPlayers);
                    engine.startMatch(newMatch);
                    matches.put(gameID, newMatch);
                    //finishedMatches.remove(gameID);
                    break;
                }
                case "DART": {
                    MatchState state = matches.get(gameID);
                    if (state == null) {/*
                        if (!finishedMatches.contains(gameID)) {
                            System.out.println("[" + gameID + "] DART ignorato: nessuna partita attiva.");
                        }*/
                        return;
                    }

                    int actingPlayer = state.getCurrentPlayerIndex();
                    int dartNumberInTurn = state.getDartsInTurn() + 1;

                    engine.applyDart(state, point, isDouble);
                    logDartState(gameID, state, actingPlayer, point, isDouble, dartNumberInTurn);

                    if (state.getStatus() == MatchState.Status.FINISHED) {
                        //finishedMatches.add(gameID);
                        System.out.println("[" + gameID + "] Partita terminata. Vincitore: G" + state.getWinnerIndex());
                        publishFinished(gameID, state.getWinnerIndex());
                        matches.remove(gameID);
                    }
                    break;
                }
                case "CRASHED":
                    //finishedMatches.remove(gameID);
                    matches.remove(gameID);
                    break;

                case "FINISHED":
                    matches.remove(gameID);
                    //finishedMatches.add(gameID);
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
}
