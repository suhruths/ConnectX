package edu.connectx;

import java.net.InetAddress;

/** Dedicated desktop launcher entry point for the ConnectX server. */
public final class ServerLauncher {
    private ServerLauncher() { }
    public static void main(String[] args) throws Exception {
        int port=args.length>0?Integer.parseInt(args[0]):5056;
        String bindHost=args.length>1?args[1]:"127.0.0.1";
        new ChatServer(port,InetAddress.getByName(bindHost)).start();
    }
}
