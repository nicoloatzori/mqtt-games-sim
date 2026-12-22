import org.eclipse.paho.client.mqttv3.MqttException;

/**
 * Implementazione del {@link Publisher} per l'hockey da tavolo.
 * @author Nicolò Atzori [20054617]
 */
public class TableHockeyPublisher extends Publisher {

    /**
     * Costruttore della classe.
     * @param broker_url URL del broker, inserire una stringa vuota per usare quello di default.
     * @param gameId identificatore del tavolo.
     * @throws MqttException errore MQTT.
     */
    protected TableHockeyPublisher(String broker_url, String gameId) throws MqttException {
        super(broker_url, gameId);
    }

    /**
     * Costruttore del topic.
     * @param gameId identificatore di un gioco.
     * @return topic sulla quale pubblicare.
     */
    @Override
    protected String buildTopic(String gameId) {
        return "hockey/" + gameId + "/events";
    }
}
