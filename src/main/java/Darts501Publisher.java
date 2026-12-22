import org.eclipse.paho.client.mqttv3.MqttException;

/**
 * Implementazione di {@link Publisher} per il gioco delle freccette.
 * @author Nicolò Atzori [20054617]
 */
public class Darts501Publisher extends Publisher {

    /**
     * Costruttore della classe.
     * @param broker_url URL del broker. Inserire una stringa vuota per usare quello di default.
     * @param gameId identificatore del bersaglio.
     * @throws MqttException errore MQTT.
     */
    protected Darts501Publisher(String broker_url, String gameId) throws MqttException {
        super(broker_url, gameId);
    }

    /**
     * Costruzione del topic sulla quale pubblicare.
     * @param gameId identificatore di un bersaglio.
     * @return topic sulla quale pubblicare.
     */
    @Override
    protected String buildTopic(String gameId) {
        return "darts/" +  gameId + "/events";
    }
}
