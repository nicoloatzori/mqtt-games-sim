import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Implementazione del simulatore dei sensori del gioco Hockey da tavolo tramite la classe astratta {@link Game}.
 * La simulazione di una partita ha una durata stabilita dal campo {@code game_length_s}.
 * I simulatori registrano un evento ogni secondo. Gli eventi sono il goal e i tiri, oltre all'inizio e alla fine della partita.
 */
public class TableHockey extends Game {

    //  tempo passato
    private int elapsed_time = 0;

    //  durata totale del gioco
    private final int game_length_s;

    /**
     * Inizializza la simulazione per un gioco con il {@link Publisher} indicato.
     *
     * @param gameID    identificativo univoco del tavolo.
     * @param publisher publisher MQTT già configurato per il gioco.
     */
    protected TableHockey(String gameID, Publisher publisher, int game_length_s) {
        super(gameID, publisher);
        this.game_length_s = game_length_s;
    }

    /**
     * Definisce le operazioni effettuate ogni tot ms.
     * In questo caso viene registrato un evento al secondo attraverso delle probabilità predefinite.
     * Gli eventi che possono essere registrati sono SHOT (tiro) e GOAL.
     * Viene inoltre presa la velocità istantanea ogni secondo in modo da registrare la velocità media del puck
     * in una partita.
     */
    @Override
    protected void tick() {
        //  incremento di un secondo nel tempo di gioco trascorso
        elapsed_time++;
        if (elapsed_time >= game_length_s) {    // termina simulazione
            scheduler.shutdown();
            System.out.println("Tempo scaduto. Sensore invia segnale di fine.");
            endTime = LocalDateTime.now();
            sendEvent("END", "{\"endTime\": \"" + endTime.toString() + "\"}");  // invio segnale di fine partita
            publisher.disconnect();
            return;
        }

        // generazione di un numero casuale per stabilire l'evento avvenuto
        if(rand.nextInt(100) < 50) {
            //  tiro effettuato dal lato A verso il lato B del campo
            System.out.println("Sensore di movimento attivato: tiro dal lato A");
            sendEvent("SHOT", "{\"side_field\": \"A\"}");

            //  il puck entra nella porta 2 (B)
            if (rand.nextInt(100) < 40) {
                System.out.println("Sensore porta B attivato (GOAL)");
                sendEvent("GOAL", "{\"goal\": \"B\"}");
            }
        }
        else {
            //  tiro effettuato dal lato B verso il lato A del campo
            System.out.println("Sensore di movimento attivato: tiro dal lato B");
            sendEvent("SHOT", "{\"side_field\": \"B\"}");

            //  il puck entra nella porta 1 (A)
            if (rand.nextInt(100) < 40) {
                System.out.println("Sensore porta A attivato (GOAL)");
                sendEvent("GOAL", "{\"goal\": \"A\"}");
            }
        }

        //  velocità istantanea del puck
        double currentSpeed = 25.0 + (rand.nextDouble() * 35.0);

        String speedStr = String.format(Locale.US, "%.2f", currentSpeed);
        System.out.println("Sensore ottico attivato: rilevato passaggio disco a " + speedStr + " km/h");

        sendEvent("SPEED_READ", "{\"km_h\": " + speedStr + "}");
    }

    /**
     * Costruzione evento di partenza della partita.
     * @param startTime istante di avvio della simulazione.
     * @return dati da inviare per avviare la partita.
     */
    @Override
    protected String buildStartData(LocalDateTime startTime) {
        return "{\"startTime\": \"" + startTime.toString() + "\"}";
    }
}
