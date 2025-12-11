package client;

import java.io.*;
import java.net.*;

public class TcpClient {

    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5000);

        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        DatagramSocket udpSocket = new DatagramSocket();
        int myUdpPort = udpSocket.getLocalPort();

        out.println("UDPPORT " + myUdpPort);

        new Thread(new UdpNotificationListener(udpSocket)).start();

        BufferedReader userIn = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("\n=== COMANDES DISPONIBLES ===");
        System.out.println("TIME      → mostra l'hora del servidor");
        System.out.println("ECHO <txt> → envia un missatge a tots els clients");
        System.out.println("COUNT     → mostra quants clients hi ha connectats");
        System.out.println("BYE       → desconnecta el client");
        System.out.println("SHUTDOWN  → apaga el servidor (només localhost)");
        System.out.println("============================\n");

        while (true) {
            System.out.print("Comanda: ");
            String cmd = userIn.readLine();

            if (cmd == null) continue;

            String[] parts = cmd.split(" ", 2);
            String op = parts[0].toUpperCase();  // case-insensitive

            // Reconstruïm la comanda per enviar-la correctament si és ECHO
            String commandToSend = cmd;
            if (!op.equals("ECHO")) {
                commandToSend = op;
            }

            out.println(commandToSend);

            if (op.equals("BYE")) break;

            String resp = in.readLine();
            if (resp != null)
                System.out.println("Resposta: " + resp);
        }

        socket.close();
        udpSocket.close();
    }
}
