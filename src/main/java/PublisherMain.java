import org.eclipse.paho.client.mqttv3.MqttException;

public class PublisherMain {
    public static void main(String[] args) {
        try {
            // HOCKEY
            /*
            TableHockeyPublisher THP1 = new TableHockeyPublisher("", "tavolo-1");
            Game tavolo1 = new TableHockey("tavolo-1", THP1, 60);
            tavolo1.startSimulation();

            TableHockeyPublisher THP2 = new TableHockeyPublisher("", "tavolo-2");
            Game tavolo2 = new TableHockey("tavolo-2", THP2, 60);
            tavolo2.startSimulation();
            */
            // FRECCETTE
            Publisher DP1 = new Darts501Publisher("", "bersaglio-1");
            Game bersaglio1 = new Darts501("bersaglio-1", DP1, 1);
            bersaglio1.startSimulation();

            Publisher DP2 = new Darts501Publisher("", "bersaglio-2");
            Game bersaglio2 = new Darts501("bersaglio-2", DP2, 2);
            bersaglio2.startSimulation();

        } catch (MqttException e) {
            System.err.println("Errore simulazione: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

