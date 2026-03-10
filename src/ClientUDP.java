import java.net.*;
import java.io.*;
import java.util.Scanner;

public class ClientUDP {
    private final DatagramSocket dSocket;
    private final InetAddress serverAddress;
    private final int port;
    private static final int BUFFER_SIZE = 1024;

    public ClientUDP(String host, int port) throws UnknownHostException, SocketException {
        this.port = port;
        this.dSocket = new DatagramSocket();
        this.serverAddress = InetAddress.getByName(host);

        // Timeout di 5 secondi per la ricezione
        this.dSocket.setSoTimeout(5000);

        System.out.println("Client pronto. Server target -> " + host + ":" + port);
    }

    public void sendMessages() {
        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                System.out.print("\nScrivi (exit per uscire): ");
                String message = input.nextLine();

                if (message.equalsIgnoreCase("exit")) break;
                if (message.trim().isEmpty()) continue;

                // Invio
                byte[] bufferOut = message.getBytes();
                DatagramPacket outPacket = new DatagramPacket(bufferOut, bufferOut.length, serverAddress, port);
                dSocket.send(outPacket);

                // Ricezione con gestione timeout
                byte[] bufferIn = new byte[BUFFER_SIZE];
                DatagramPacket inPacket = new DatagramPacket(bufferIn, bufferIn.length);

                try {
                    dSocket.receive(inPacket);
                    String response = new String(inPacket.getData(), 0, inPacket.getLength());
                    System.out.println("RISPOSTA: " + response);
                } catch (SocketTimeoutException e) {
                    System.err.println("Errore: Il server non risponde (Timeout).");
                }
            }
        } catch (IOException e) {
            System.err.println("Errore IO: " + e.getMessage());
        }
    }

    public void close() {
        if (!dSocket.isClosed()) dSocket.close();
        System.out.println("Connessione chiusa.");
    }
}