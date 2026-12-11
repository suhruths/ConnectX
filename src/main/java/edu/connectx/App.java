package edu.connectx;

import javax.swing.*;
import java.net.InetAddress;

public final class App {
    private App() { }
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equalsIgnoreCase("server")) {
            int port = args.length > 1 ? Integer.parseInt(args[1]) : 5056;
            String bindAddress = args.length > 2 ? args[2] : "127.0.0.1";
            new ChatServer(port, InetAddress.getByName(bindAddress)).start();
            return;
        }
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5056;
        SwingUtilities.invokeLater(() -> new ChatWindow(host, port).showLogin());
    }
}
