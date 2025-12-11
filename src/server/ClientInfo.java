package server;

import java.net.*;

public class ClientInfo {
    public InetAddress address;
    public int udpPort;

    public ClientInfo(InetAddress address, int udpPort) {
        this.address = address;
        this.udpPort = udpPort;
    }
}
