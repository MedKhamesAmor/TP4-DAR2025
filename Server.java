import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class Server {
    private static final int PORT = 1234;
    private DatagramSocket socket;
    private List<InetSocketAddress> clients;
    private boolean running;

    public Server() {
        try {
            socket = new DatagramSocket(PORT);
            clients = new ArrayList<>();
            running = true;
            System.out.println("Serveur UDP démarré sur le port " + PORT);
        } catch (SocketException e) {
            System.err.println("Erreur lors du démarrage du serveur: " + e.getMessage());
        }
    }

    public void start() {
        byte[] buffer = new byte[1024];

        while (running) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String message = new String(packet.getData(), 0, packet.getLength());
                InetSocketAddress clientAddress = new InetSocketAddress(packet.getAddress(), packet.getPort());

                if (!isClientRegistered(clientAddress)) {
                    clients.add(clientAddress);
                    System.out.println("Nouveau client connecté: " + clientAddress);
                }

                System.out.println("Message reçu de " + clientAddress + ": " + message);

                broadcastMessage(message, clientAddress);

            } catch (IOException e) {
                System.err.println("Erreur lors de la réception du message: " + e.getMessage());
            }
        }
    }

    private boolean isClientRegistered(InetSocketAddress address) {
        for (InetSocketAddress client : clients) {
            if (client.getAddress().equals(address.getAddress()) && client.getPort() == address.getPort()) {
                return true;
            }
        }
        return false;
    }

    private void broadcastMessage(String message, InetSocketAddress sender) {
        for (InetSocketAddress client : clients) {
            if (!client.equals(sender)) {
                try {
                    byte[] data = message.getBytes();
                    DatagramPacket packet = new DatagramPacket(data, data.length, client.getAddress(), client.getPort());
                    socket.send(packet);
                } catch (IOException e) {
                    System.err.println("Erreur lors de l'envoi au client " + client + ": " + e.getMessage());
                }
            }
        }
    }

    public static void main(String[] args) {
        Server server = new Server();
        server.start();
    }
}