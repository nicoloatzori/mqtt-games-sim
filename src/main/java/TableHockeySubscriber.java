import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementazione di {@link Subscriber} per l'hockey da tavolo.
 * @author Nicolò Atzori [20054617]
 */
public class TableHockeySubscriber extends Subscriber {
    /**
     * Costruttore della classe.
     * @param brokerUrl URL del broker, inserire una stringa vuota per usare quello di default.
     * @throws MqttException errore MQTT.
     */
    protected TableHockeySubscriber(String brokerUrl) throws MqttException {
        super(brokerUrl);
    }

    /**
     * Costruisce la stringa del topic sulla quale rimanere in ascolto.
     * @return topic sulla quale rimanere in ascolto.
     * Utilizza la wildcard '+' per rimanere in ascolto su ogni tavolo.
     */
    @Override
    protected String buildTopicFilter() {
        return "hockey/+/events";
    }

    /**
     * Classe per tenere traccia dello stato di una partita.
     */
    private static class GameState {
        int scoreSide1 = 0; // punteggio lato A
        int scoreSide2 = 0; // punteggio lato B
        int shotsSide1 = 0; // tiri effettuati dal lato A
        int shotsSide2 = 0; // tiri effettuati dal lato B
        double sumSpeed = 0.0; // somma delle velocità rilevate
        int speedReadingsCount = 0; // contatore rilevazioni della velocità
        String startTime = ""; // data e ora di inizio
        String endTime = "";   // data e ora di fine
    }

    //  mappa per mantenere i dati delle partite in corso
    private final Map<String, GameState> activeGames = new ConcurrentHashMap<>();


    /**
     * Definisce il comportamento a ogni messaggio letto.
     * Estrae i dati dal messaggio e in base al contenuto applica le regole del gioco.
     * @param topic name of the topic on the message was published to
     * @param message the actual message.
     * @throws Exception
     */
    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        //  conversione da payload java in stringa
        String jsonPayload = new String(message.getPayload());

        //  estrazione identificatore del gioco dalla stringa del topic
        String[] topicParts = topic.split("/");
        if (topicParts.length < 3) return; //   se non contiene tutte le parti (hockey/gameid/events) ritorna
        String gameId = topicParts[1];  // hockey/[gameid]/events

        //  parsing della stringa in JsonObject (classe della libreria Gson)
        JsonObject payloadObj = JsonParser.parseString(jsonPayload).getAsJsonObject();

        //  controlla esistenza di eventType
        if (!payloadObj.has("eventType")) return;

        //  estrazione tipo evento (START, SHOT, ..., END)
        String eventType = payloadObj.get("eventType").getAsString();

        //  estrazione dati dal messaggio sotto forma di JsonObject
        JsonObject data = payloadObj.has("data") && !payloadObj.get("data").isJsonNull()
                ? payloadObj.get("data").getAsJsonObject()
                : new JsonObject();

        //  gestione della disconnessione anomala del simulatore
        if (eventType.equals("CRASHED")) {
            System.err.println("Simulatore offline.");
            activeGames.remove(gameId); //  rimozione della partita corrotta
            return;
        }

        //  recupera se esiste un GameState dalla mappa, se non c'è lo crea
        GameState state = activeGames.computeIfAbsent(gameId, k -> new GameState());

        switch (eventType) {
            case "START":
                System.out.println("Iniziata nuova partita su " + gameId);
                // sovrascrive i dati presenti.
                // non può creare errori, è impossibile che due partite inizino sullo stesso tavolo prima della fine della prima.
                GameState newState = new GameState();

                // data e ora di inizio
                newState.startTime = data.get("startTime").getAsString();
                activeGames.put(gameId, newState);
                break;

            case "SHOT":
                // estrazione del lato dalla quale arriva il tiro
                String side_field = data.get("side_field").getAsString();

                if (side_field.equals("A")) state.shotsSide1++;
                else state.shotsSide2++;
                break;

            case "GOAL":
                //  estrazione del lato in cui è entrato il puck
                String portaTarget = data.get("goal").getAsString();

                if (portaTarget.equals("B")) {
                    state.scoreSide1++;
                    System.out.println("Goal per il lato A su " + gameId);
                } else if (portaTarget.equals("A")) {
                    state.scoreSide2++;
                    System.out.println("Goal per il lato B su " + gameId);
                }
                break;

            case "SPEED_READ":
                //  estrazione velocità istantanea del puck
                double speed = data.get("km_h").getAsDouble();

                state.sumSpeed += speed;
                state.speedReadingsCount++;
                break;

            case "END":
                state.endTime = data.get("endTime").getAsString();

                System.out.println("\n--- PARTITA TERMINATA SU " + gameId + " ---");

                //  elaborazione
                processData(gameId, state);

                //  rimozione della partita
                activeGames.remove(gameId);
                break;

            default:
                System.err.println("Evento sconosciuto: " + eventType);
                break;
        }
    }

    /**
     * Elaborazione delle statistiche della partita.
     * @param gameId identificatore del tavolo.
     * @param state stato finale della partita.
     */
    private void processData(String gameId, GameState state) {
        //  calcolo precisione per il lato A
        double accuracySide1 = (state.shotsSide1 > 0) ? ((double) state.scoreSide1 / state.shotsSide1) * 100 : 0.0;

        // calcolo precisione per il lato B
        double accuracySide2 = (state.shotsSide2 > 0) ? ((double) state.scoreSide2 / state.shotsSide2) * 100 : 0.0;

        // velocità media puck
        double avgSpeed = (state.speedReadingsCount > 0) ? (state.sumSpeed / state.speedReadingsCount) : 0.0;

        // determina vincitore
        String winner;
        if (state.scoreSide1 > state.scoreSide2) winner = "LATO_A";
        else if (state.scoreSide2 > state.scoreSide1) winner = "LATO_B";
        else winner = "PAREGGIO";

        //  formattazione JSON per l'invio al server
        // Locale.US forza il . al posto di , nei decimali
        String finalRestPayload = String.format(Locale.US,
                "{\n" +
                        "  \"gameId\": \"%s\",\n" +
                        "  \"startTime\": \"%s\",\n" +
                        "  \"endTime\": \"%s\",\n" +
                        "  \"winner\": \"%s\",\n" +
                        "  \"stats_A\": { \"goal\": %d, \"shot\": %d, \"accuracy\": %.2f },\n" +
                        "  \"stats_B\": { \"goal\": %d, \"shot\": %d, \"accuracy\": %.2f },\n" +
                        "  \"avg_speed_km/h\": %.2f\n" +
                        "}",
                gameId, state.startTime, state.endTime, winner,
                state.scoreSide1, state.shotsSide1, accuracySide1,
                state.scoreSide2, state.shotsSide2, accuracySide2,
                avgSpeed
        );

        System.out.println("JSON pronto per l'invio al server:");
        System.out.println(finalRestPayload);
        System.out.println("---------------------------------------------------\n");
    }
}
