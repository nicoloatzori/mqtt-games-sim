import org.eclipse.paho.client.mqttv3.MqttException;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Classe astratta rappresentante il simulatore dei sensori di un gioco.
 * @author Nicolò Atzori [20054617]
 */
public abstract class Game {
    // identificatore del tavolo/bersaglio
    protected final String gameID;
    protected final Publisher publisher;
    protected final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    protected final Random rand = new Random();

    protected LocalDateTime startTime;
    protected LocalDateTime endTime;

    /**
     * Inizializza la simulazione per un gioco con il {@link Publisher} indicato.
     *
     * @param gameID    identificativo univoco del gioco/tavolo/bersaglio.
     * @param publisher publisher MQTT già configurato per il gioco.
     */
    protected Game(String gameID, Publisher publisher) {
        if (gameID == null || gameID.isBlank()) {
            throw new IllegalArgumentException("gameID non può essere vuoto");
        }
        if (publisher == null) {
            throw new IllegalArgumentException("publisher non può essere null");
        }
        this.gameID = gameID;
        this.publisher = publisher;
    }

    /**
     * Funzione per variare il tempo tra un tick e l'altro, necessario per velocizzare
     * le partite di freccette, altrimenti troppo lunghe da simulare.
     * @return Tempo in millisecondi che passa tra un tick e l'altro.
     */
    protected long getTickPeriodMillis() {
        return 1000L;
    }

    /**
     * Avvia la simulazione.
     */
    public void startSimulation() {
        this.startTime = LocalDateTime.now();
        sendEvent("START", buildStartData(startTime));
        scheduler.scheduleAtFixedRate(this::tick, 0, getTickPeriodMillis(), TimeUnit.MILLISECONDS);
    }

    /**
     * Arresta la simulazione, chiude lo scheduler, esegue eventuali
     * operazioni di chiusura della sottoclasse e disconnette il {@link Publisher}.
     */
    public synchronized void endSimulation() {
        if (scheduler.isShutdown()) {
            return;
        }
        this.endTime = LocalDateTime.now();
        scheduler.shutdownNow();
        try {
            if(scheduler.awaitTermination(500, java.util.concurrent.TimeUnit.MILLISECONDS))
                System.out.println("Simulazione terminata: " + gameID);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        onStop();
        publisher.disconnect();
    }

    /**
     * Operazioni da effettuare prima di terminare la simulazione.
     * Di default non vengono effettuate operazioni.
     */
    protected void onStop() {
    }

    /**
     * Definisce le operazioni da effettuare ogni tot ms.
     */
    protected abstract void tick();

    /**
     * Invia l'evento tramite il {@link Publisher} scelto.
     * @param eventType Tipo di evento da inviare.
     * @param data Dati da inviare in formato JSON.
     */
    protected void sendEvent(String eventType, String data) {
        try {
            String jsonPayload = String.format("{\"eventType\": \"%s\", \"data\": %s}", eventType, data);
            publisher.publishEvent(jsonPayload);
        } catch (MqttException e) {
            if (!scheduler.isShutdown()) {
                System.err.println("Errore MQTT (code=" + e.getReasonCode() + "): " + e.getMessage());
                if (e.getCause() != null) {
                    System.err.println("Causa: " + e.getCause());
                }
            }
        }
    }

    /**
     * Costruisce il contenuto JSON per il campo data dell'evento START.
     *
     * @param startTime istante di avvio della simulazione.
     * @return stringa JSON per {@code data}.
     */
    protected abstract String buildStartData(LocalDateTime startTime);
}
