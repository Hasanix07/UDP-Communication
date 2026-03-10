import java.net.*;
import java.io.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ServerUDP {
    private final int port;
    private static final int BUFFER_SIZE = 1024;

    public ServerUDP(int port) {
        this.port = port;
    }

    public void start() {
        // Il socket si chiude automaticamente a fine blocco
        try (DatagramSocket dSocket = new DatagramSocket(port)) {
            System.out.println("Server UDP in ascolto sulla porta: " + port);

            while (true) {
                byte[] bufferIn = new byte[BUFFER_SIZE];
                DatagramPacket inPacket = new DatagramPacket(bufferIn, bufferIn.length);

                // Ricezione (bloccante)
                dSocket.receive(inPacket);

                String messageIn = new String(inPacket.getData(), 0, inPacket.getLength()).trim();
                System.out.printf("[%s:%d] inviato: %s%n",
                        inPacket.getAddress(), inPacket.getPort(), messageIn);

                // Risposta con orario
                String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                String messageOut = "Ricevuto alle " + time + ": " + messageIn.toUpperCase();
                byte[] bufferOut = messageOut.getBytes();

                DatagramPacket outPacket = new DatagramPacket(
                        bufferOut, bufferOut.length, inPacket.getAddress(), inPacket.getPort());

                dSocket.send(outPacket);
            }
        } catch (IOException e) {
            System.err.println("Errore Server: " + e.getMessage());
        }
    }
}