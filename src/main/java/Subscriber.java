import java.util.UUID;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/**
 * Classe astratta rappresentante i subscriber.
 * @author Nicolò Atzori [20054617]
 * */
public abstract class Subscriber implements MqttCallback {
    //public static final String BROKER_URL = "tcp://test.mosquitto.org:1883";
    public static final String BROKER_URL = "tcp://broker.hivemq.com:1883";

    protected final String brokerUrl;
    protected final String topicFilter;
    protected final MqttClient mqttClient;

    /**
     * Costruttore della classe Subscriber.
     * @param brokerUrl URL del broker, inserire una stringa vuota per usare quello di default.
     * @throws MqttException errore MQTT.
     */
    protected Subscriber(String brokerUrl) throws MqttException {
        this.brokerUrl = (brokerUrl != null && !brokerUrl.isBlank()) ? brokerUrl : BROKER_URL;
        this.topicFilter = buildTopicFilter();

        String clientId = "Subscriber-" + UUID.randomUUID();
        this.mqttClient = new MqttClient(this.brokerUrl, clientId, new MemoryPersistence());

        // opzioni connessione
        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(true);
        options.setAutomaticReconnect(true);
        options.setConnectionTimeout(10);
        options.setKeepAliveInterval(30);

        this.mqttClient.setCallback(this);
        this.mqttClient.connect(options);
        this.mqttClient.subscribe(this.topicFilter, 1);
    }

    /**
     * Costruzione del topic alla quale il subscriber si iscrive.
     * @return topic alla quale iscriversi.
     */
    protected abstract String buildTopicFilter();

    /**
     * Operazioni effettuate quando la connessione viene sospesa.
     * @param cause the reason behind the loss of connection.
     */
    @Override
    public void connectionLost(Throwable cause) {
        System.err.println("Connessione persa: " + (cause != null ? cause.getMessage() : "causa sconosciuta"));
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // non usato
    }

    /**
     * Disconnette il subscriber.
     */
    public void disconnect() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.disconnect();
                System.out.println("Disconnessione completata.");
            }
        } catch (MqttException e) {
            System.err.println("Errore disconnessione subscriber: " + e.getMessage());
        }
    }
}