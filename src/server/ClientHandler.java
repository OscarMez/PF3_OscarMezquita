package server;

import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private InetAddress ip;
    private int udpPort = -1;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.ip = socket.getInetAddress();
    }

    @Override
    public void run() {
        try {
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            TcpServer.broadcast("NEW_CLIENT|" + ip.getHostAddress() + " s'ha connectat");

            String line;
            while ((line = in.readLine()) != null) {
                String[] parts = line.split(" ", 2);
                String cmd = parts[0].toUpperCase(); // case-insensitive

                switch (cmd) {

                    case "UDPPORT":
                        udpPort = Integer.parseInt(parts[1]);
                        TcpServer.clients.add(new ClientInfo(ip, udpPort));
                        break;

                    case "TIME":
                        out.println(new java.util.Date().toString());
                        break;

                    case "ECHO":
                        if (parts.length > 1) {
                            TcpServer.broadcast("ECHO|" + parts[1]);  // envia a tots via UDP
                            out.println("Missatge enviat a tots els clients");  // confirma al client
                        } else {
                            out.println("Falta el text.");
                        }
                        break;

                    case "COUNT":
                        out.println("Clients connectats: " + TcpServer.clients.size());
                        break;

                    case "BYE":
                        out.println("Adéu!");
                        socket.close();
                        removeClient();
                        return;

                    case "SHUTDOWN":
                        if (ip.isLoopbackAddress()) {
                            System.out.println("Servidor tancat manualment.");
                            System.exit(0);
                        } else {
                            out.println("Només localhost pot tancar el servidor.");
                        }
                        break;

                    default:
                        out.println("Comanda no reconeguda.");
                }
            }

        } catch (Exception e) {
            // Quan cauen o tanquen de cop
        } finally {
            removeClient();
        }
    }

    private void removeClient() {
        if (udpPort != -1) {
            TcpServer.clients.removeIf(c -> c.address.equals(ip) && c.udpPort == udpPort);
        }

        TcpServer.broadcast("CLIENT_LEFT|" + ip.getHostAddress() + " s'ha desconnectat");
        TcpServer.broadcast("TOTAL|Actualment hi ha " + TcpServer.clients.size() + " clients");
    }
}
