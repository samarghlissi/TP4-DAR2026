package etape2;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClientUDP {
    public static void main(String[] args) throws Exception {
        String hote = args.length > 0 ? args[0] : "localhost";
        InetAddress adresseServeur = InetAddress.getByName(hote);
        int port = 1234;

        Scanner sc = new Scanner(System.in);
        System.out.print("Nom d'utilisateur : ");
        String nom = sc.nextLine().trim();

        DatagramSocket socket = new DatagramSocket();
        System.out.println("Tapez vos messages ('quit' pour quitter).");
        while (sc.hasNextLine()) {
            String texte = sc.nextLine();
            if (texte.equalsIgnoreCase("quit")) break;
            byte[] data = ("[" + nom + "] : " + texte).getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(data, data.length, adresseServeur, port));
        }
        socket.close();
        sc.close();
    }
}