package etape3;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClientChatUDP {
    public static void main(String[] args) throws Exception {
        InetAddress adresseServeur = InetAddress.getByName(args.length > 0 ? args[0] : "localhost");
        int port = 1234;

        Scanner sc = new Scanner(System.in);
        System.out.print("Nom d'utilisateur : ");
        String nom = sc.nextLine().trim();

        DatagramSocket socket = new DatagramSocket();

        Thread reception = new Thread(() -> {
            byte[] buffer = new byte[1024];
            try {
                while (!socket.isClosed()) {
                    DatagramPacket p = new DatagramPacket(buffer, buffer.length);
                    socket.receive(p);
                    System.out.println(new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8));
                }
            } catch (Exception e) {
            }
        });
        reception.setDaemon(true);
        reception.start();

        envoyer(socket, adresseServeur, port, "[" + nom + "] : a rejoint le chat");  
        System.out.println("Tapez vos messages ('quit' pour quitter).");
        while (sc.hasNextLine()) {
            String texte = sc.nextLine();
            if (texte.equalsIgnoreCase("quit")) {
                envoyer(socket, adresseServeur, port, "[" + nom + "] : a quitte le chat");
                break;
            }
            envoyer(socket, adresseServeur, port, "[" + nom + "] : " + texte);
        }
        socket.close();
        sc.close();
    }

    private static void envoyer(DatagramSocket s, InetAddress a, int port, String msg) throws Exception {
        byte[] data = msg.getBytes(StandardCharsets.UTF_8);
        s.send(new DatagramPacket(data, data.length, a, port));
    }
}