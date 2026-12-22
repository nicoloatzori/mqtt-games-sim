import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.UUID;

/**
 * Classe astratta rappresentante il publisher.
 * @author Nicolò Atzori [20054617]
 */
public abstract class Publisher {
    //  URL del broker
    //public static final String BROKER_URL = "tcp://test.mosquitto.org:1883";
    public static final String BROKER_URL = "tcp://broker.hivemq.com:1883";
    protected MqttClient client;
    private final String broker_url;
    protected String topic;

    /**
     * Costruttore della classe Publisher
     * @param broker_url URL del broker, inserire una stringa vuota per usare quello di default.
     * @param gameId identificatore del gioco.
     * @throws MqttException errore MQTT.
     */
    protected Publisher(String broker_url, String gameId) throws MqttException {
        if (gameId == null || gameId.isBlank()) {
            throw new IllegalArgumentException("gameId non può essere vuoto");
        }

        //  se non modificato utilizza il link standard di Mosquitto/hivemq
        this.broker_url = (broker_url != null && !broker_url.isBlank()) ? broker_url : BROKER_URL;

        //  gameId identifica un tavolo da gioco (es. tavolo-1 o bersaglio-1)
        this.topic = buildTopic(gameId);
        connect();
    }

    /**
     * Costruisce il topic nella quale verranno pubblicati i dati.
     * @param gameId identificatore di un gioco.
     * @return topic nella quale pubblicare.
     */
    protected abstract String buildTopic(String gameId);

    /**
     * Connessione al broker.
     */
    private void connect() {
        try {
            // impostazioni riguardanti la connessione
            MqttConnectOptions connOpts = new MqttConnectOptions();
            connOpts.setAutomaticReconnect(true);
            connOpts.setCleanSession(true);
            connOpts.setConnectionTimeout(10);

            //  fine inaspettata della partita (last will testament)
            String lwtMessage = "{\"eventType\": \"CRASHED\", \"data\": {}}";
            connOpts.setWill(this.topic, lwtMessage.getBytes(), 1, false);

            //  identificatore univoco
            String clientId = "SensorPublisher-" + UUID.randomUUID();
            client = new MqttClient(this.broker_url, clientId, new MemoryPersistence());
            client.connect(connOpts);
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Pubblicazione evento.
     * @param jsonPayload payload JSON da inviare.
     * @throws MqttException
     */
    public synchronized void publishEvent(String jsonPayload) throws MqttException {
        if(client != null && client.isConnected()) {
            MqttMessage message = new MqttMessage(jsonPayload.getBytes());
            message.setQos(1);
            client.publish(this.topic, message);
        } else {
            System.err.println("Impossibile inviare: Client MQTT non connesso.");
        }
    }

    /**
     * Disconnette il publisher.
     */
    public synchronized void disconnect() {
        try {
            if (client != null && client.isConnected()) {
                client.disconnect();
                System.out.println("Disconnessione completata.");
            }
        } catch (MqttException e) {
            System.err.println("Errore disconnessione MQTT: " + e.getMessage());
        }
    }
}
