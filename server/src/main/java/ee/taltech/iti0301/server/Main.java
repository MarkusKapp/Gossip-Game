package ee.taltech.iti0301.server;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            new ChatServer();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error starting the server: " + e.getMessage());
            System.err.println("Make sure the port is not already in use.");
            System.exit(1);
        }
    }
}
