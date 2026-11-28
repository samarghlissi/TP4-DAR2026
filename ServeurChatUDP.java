package etape3;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;


public class ServeurChatUDP {
    public static final int PORT = 1234;
    private static final Set<SocketAddress> clients = new CopyOnWriteArraySet<>();

    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(null);
        socket.bind(new InetSocketAddress(PORT));
        System.out.println("Serveur de chat UDP en ecoute sur le port " + PORT + "...");

        byte[] buffer = new byte[1024];
        while (true) {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);
            SocketAddress expediteur = packet.getSocketAddress();
            String message = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);

            if (clients.add(expediteur)) {
                System.out.println("Nouveau client enregistre : " + expediteur
                        + " (total : " + clients.size() + ")");
            }
            System.out.println("De " + expediteur + " -> " + message);

            byte[] data = message.getBytes(StandardCharsets.UTF_8);
            for (SocketAddress dest : clients) {
                if (!dest.equals(expediteur)) {
                    socket.send(new DatagramPacket(data, data.length, dest));
                }
            }
        }
    }
}
