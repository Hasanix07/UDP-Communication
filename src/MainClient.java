public class MainClient {
    public static void main(String[] args) {
        try {
            ClientUDP client = new ClientUDP("localhost", 5000);
            client.sendMessages();
            client.close();
        } catch(Exception e) {
            System.err.println("Errore fatale client: " + e.getMessage());
        }
    }
}