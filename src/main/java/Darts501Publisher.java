import org.eclipse.paho.client.mqttv3.MqttException;

public class Darts501Publisher extends Publisher {

    protected Darts501Publisher(String broker_url, String gameId) throws MqttException {
        super(broker_url, gameId);
    }

    @Override
    protected String buildTopic(String gameId) {
        return "darts/" +  gameId + "/events";
    }
}
