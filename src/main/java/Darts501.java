import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Implementazione del simulatore dei sensori per il gioco delle freccette (variante 501)
 * tramite la classe {@link Game}.
 * La classe simula freccette che arrivano sul bersaglio con velocità dettata da
 * {@code getTickPeriodMillis}. I punteggi sono definiti da percentuali statiche
 * all'interno della funzione {@code tick()}.
 * La logica del gioco è gestita in {@link GameEngine}, {@link MatchState} e {@link Darts501Subscriber}.
 * @author Nicolò Atzori [20054617]
 */
public class Darts501 extends Game {

    private final int numPlayers;
    private MqttClient stopClient;

    /**
     * Costruttore della classe.
     * Rispetto alla classe astratta introduce il numero di giocatori.
     * @param gameID identificatore del gioco.
     * @param publisher publisher scelto.
     * @param numPlayers numero di giocatori nella partita.
     */
    protected Darts501(String gameID, Publisher publisher, int numPlayers) {
        super(gameID, publisher);
        this.numPlayers = numPlayers;
    }

    /**
     * Avvia la simulazione e un listener sul broker per capire quando la partita termina.
     */
    @Override
    public void startSimulation() {
        super.startSimulation();
        startStopListener();
    }

    /**
     * Avvia il listener per fermare il simulatore.
     * Essendo questa classe semplicemente un simulatore di lanci di freccette
     * (o meglio, dei sensori sul bersaglio),
     * non ha la logica per gestire nessun aspetto della partita.
     */
    private void startStopListener() {
        try {
            String clientId = "DartsStop-" + this.gameID + "-" + UUID.randomUUID();
            this.stopClient = new MqttClient(Publisher.BROKER_URL, clientId, new MemoryPersistence());

            MqttConnectOptions opts = new MqttConnectOptions();

            // opzioni sulla connessione
            opts.setCleanSession(true);
            opts.setAutomaticReconnect(true);
            opts.setConnectionTimeout(10);

            this.stopClient.connect(opts);

            // iscrizione al topic e definizione messageArrived
            this.stopClient.subscribe("darts/" + this.gameID + "/events", 1, (topic, msg) -> {
                try {
                    JsonObject json = JsonParser.parseString(new String(msg.getPayload())).getAsJsonObject();
                    String eventType = json.has("eventType") && !json.get("eventType").isJsonNull() ? json.get("eventType").getAsString() : "";
                    if ("FINISHED".equals(eventType)) {
                        new Thread(this::endSimulation, "darts-stop-" + this.gameID).start();
                    }
                } catch (Exception ignored) {
                }
            });
        } catch (MqttException e) {
            System.err.println("Errore listener stop Darts: " + e.getMessage());
        }
    }

    /**
     * Operazioni effettuate prima di fermare il simulatore.
     */
    @Override
    protected void onStop() {
        if (stopClient == null) {
            return;
        }
        try {
            if (stopClient.isConnected()) {
                stopClient.disconnect(500);
            }
        } catch (MqttException e) {
            try {
                stopClient.disconnectForcibly(250, 250);
            } catch (MqttException ignored) {
            }
        }
    }

    /**
     * Definizione eventi rilevati dai sensori simulati.
     * SINGLE: 77%
     * DOUBLE: 10%
     * TRIPLE: 6%
     * OUTER_BULLSEYE: 2%
     * BULLSEYE: 1%
     * MISS: 4%
     *
     * Il bullseye conta anche come doppio.
     */
    @Override
    protected void tick() {
        if (scheduler.isShutdown()) {
            return;
        }

        // segmento sulla quale arriva la freccetta
        int dart;

        dart = rand.nextInt(100);

        String segmentType = "";
        int point;
        boolean isDouble = false;   // la partita si chiude solo se viene colpito un doppio

        // 77% di probabilità che il dardo colpisca i segmenti bianchi o neri (1-20)
        if (dart <= 76) {
            point = rand.nextInt(20) + 1;
            segmentType = "SINGLE";
        }
        // 10% di probabilità che il dardo faccia doppio
        else if (dart <= 86) {
            point = (rand.nextInt(20) + 1) * 2;
            isDouble = true;
            segmentType = "DOUBLE";
        }
        // 6% che il dardo faccia triplo
        else if (dart <= 92) {
            point = (rand.nextInt(20) + 1) * 3;
            segmentType = "TRIPLE";
        }
        // 2% che il dardo colpisca il centro esterno
        else if (dart <= 94) {
            point = 25;
            segmentType = "OUTER_BULLSEYE";
        }
        // 1% che il dardo faccia centro
        else if (dart == 95) {
            point = 50;
            isDouble = true;    // il centro viene visto come un doppio 25
            segmentType = "BULLSEYE";
        }
        // 4% che il dardo manchi il bersaglio
        else {
            point = 0;
            segmentType = "MISS";
        }

        System.out.println("Freccetta tirata: " + point + " punti.");

        sendEvent("DART", "{\"point\":" + point + ", \"isDouble\": " + isDouble + ", \"segmentType\": \"" + segmentType + "\"}");
    }

    /**
     * Creazione payload per evento di avvio partita.
     * @param startTime istante di avvio della simulazione.
     * @return
     */
    @Override
    protected String buildStartData(LocalDateTime startTime) {
        return "{\"startTime\": \"" + startTime.toString() + "\", \"numPlayers\": " + this.numPlayers + "}";
    }

    /**
     * Definisce la frequenza dei tick. In questo caso 10 volte al secondo per velocizzare la chiusura della partita.
     * @return frequenza eventi.
     */
    @Override
    protected long getTickPeriodMillis() {
        return 100L; // circa 3 tick al secondo, distribuiti
    }
}
