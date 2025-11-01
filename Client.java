import java.io.IOException;
import java.net.*;
import java.util.Scanner;

public class Client {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 1234;

    private DatagramSocket socket;
    private InetAddress serverAddress;
    private String username;
    private boolean running;

    public Client() {
        try {
            socket = new DatagramSocket();
            serverAddress = InetAddress.getByName(SERVER_HOST);
            running = true;
        } catch (SocketException | UnknownHostException e) {
            System.err.println("Erreur lors du démarrage du client: " + e.getMessage());
        }
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Entrez votre nom d'utilisateur: ");
        username = scanner.nextLine();

        System.out.println("Connecté au serveur. Tapez vos messages (tapez 'quit' pour quitter):");

        Thread receiveThread = new Thread(this::receiveMessages);
        receiveThread.start();

        while (running) {
            String input = scanner.nextLine();

            if ("quit".equalsIgnoreCase(input)) {
                running = false;
                break;
            }

            String formattedMessage = "[" + username + "]: " + input;
            sendMessage(formattedMessage);
        }

        scanner.close();
        socket.close();
        System.out.println("Client déconnecté.");
    }

    private void sendMessage(String message) {
        try {
            byte[] data = message.getBytes();
            DatagramPacket packet = new DatagramPacket(data, data.length, serverAddress, SERVER_PORT);
            socket.send(packet);
        } catch (IOException e) {
            System.err.println("Erreur lors de l'envoi du message: " + e.getMessage());
        }
    }

    private void receiveMessages() {
        byte[] buffer = new byte[1024];

        while (running) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String receivedMessage = new String(packet.getData(), 0, packet.getLength());
                System.out.println(receivedMessage);

            } catch (IOException e) {
                if (running) {
                    System.err.println("Erreur lors de la réception du message: " + e.getMessage());
                }
            }
        }
    }

    public static void main(String[] args) {
        Client client = new Client();
        client.start();
    }
}