package server;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class TcpServer {

    public static final int TCP_PORT = 5000;
    public static final int UDP_PORT = 6000;

    public static List<ClientInfo> clients = new CopyOnWriteArrayList<>();
    public static DatagramSocket udpSocket;

    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(TCP_PORT);
        udpSocket = new DatagramSocket(UDP_PORT);

        System.out.println("Servidor NetMonitor en marxa...");

        while (true) {
            Socket clientSocket = serverSocket.accept();
            new Thread(new ClientHandler(clientSocket)).start();
        }
    }

    public static void broadcast(String message) {
        for (ClientInfo c : clients) {
            try {
                byte[] data = message.getBytes();
                DatagramPacket packet = new DatagramPacket(
                        data, data.length, c.address, c.udpPort
                );
                udpSocket.send(packet);
            } catch (Exception e) {
                System.out.println("Error enviant UDP a " + c.address);
            }
        }
    }
}
