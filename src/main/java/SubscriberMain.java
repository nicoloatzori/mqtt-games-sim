import org.eclipse.paho.client.mqttv3.MqttException;

public class SubscriberMain {
    public static void main(String[] args) {
        try {
            // HOCKEY
            TableHockeySubscriber THS = new TableHockeySubscriber("");

            // FRECCETTE
            Darts501Subscriber THD = new Darts501Subscriber("");

            System.out.println("In ascolto su eventi MQTT...");
        } catch (MqttException e) {
            System.err.println("Errore subscriber: " + e.getMessage());
            e.printStackTrace();
        }
    }
}