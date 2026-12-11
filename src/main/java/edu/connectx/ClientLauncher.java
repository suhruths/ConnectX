package edu.connectx;

import javax.swing.SwingUtilities;

/** Dedicated desktop launcher entry point for the Swing client. */
public final class ClientLauncher {
    private ClientLauncher() { }
    public static void main(String[] args) {
        String host=args.length>0?args[0]:"127.0.0.1";
        int port=args.length>1?Integer.parseInt(args[1]):5056;
        SwingUtilities.invokeLater(()->new ChatWindow(host,port).showLogin());
    }
}
