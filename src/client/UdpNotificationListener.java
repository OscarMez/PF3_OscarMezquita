package client;

import java.net.*;

public class UdpNotificationListener implements Runnable {

    private DatagramSocket socket;

    public UdpNotificationListener(DatagramSocket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        byte[] buffer = new byte[1024];

        while (true) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String msg = new String(packet.getData(), 0, packet.getLength());

                System.out.println("\n[NOTIFICACIÓ UDP] " + msg);
                System.out.print("Comanda: ");

            } catch (Exception e) {
                return;
            }
        }
    }
}
