import org.eclipse.paho.client.mqttv3.MqttException;

/**
 * Implementazione del publisher per l'hockey da tavolo tramtite la classe astratta {@link Publisher}.
 */
public class TableHockeyPublisher extends Publisher {

    /**
     * Costruttore della classe.
     * Richiama semplicemente il costruttore della classe astratta {@link Publisher}.
     * @param broker_url
     * @param gameId
     * @throws MqttException
     */
    protected TableHockeyPublisher(String broker_url, String gameId) throws MqttException {
        super(broker_url, gameId);
    }

    /**
     * Costruttore del topic.
     * @param gameId identificatore di un gioco.
     * @return
     */
    @Override
    protected String buildTopic(String gameId) {
        return "hockey/" + gameId + "/events";
    }
}
