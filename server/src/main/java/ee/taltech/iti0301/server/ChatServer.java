package ee.taltech.iti0301.server;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.FrameworkMessage;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;
import com.esotericsoftware.minlog.Log;

import java.io.IOException;

import static ee.taltech.iti0301.server.Network.Message;

public class ChatServer {
    private final Server server;

    public ChatServer() throws IOException {
        Log.set(Log.LEVEL_DEBUG);  // Log.LEVEL_INFO for less verbosity

        server = new Server();
        Network.register(server);

        server.addListener(new Listener() {
            public void connected(Connection c) {
                sendMessageTo(c.getID(),
                    "Welcome to anonchat. %d other users online.".formatted(server.getConnections().length - 1));

                sendMessageToAllExcept(c.getID(),
                    "User #%d has joined the chat.".formatted(c.getID()));
            }

            public void disconnected(Connection c) {
                sendMessageToAllExcept(c.getID(),
                    "User #%d has left the chat.".formatted(c.getID()));
            }

            public void received(Connection c, Object o) {
                if (o == null || o instanceof FrameworkMessage.KeepAlive) {
                    return;
                }

                if (o instanceof Message) {
                    Log.info("Received message: '%s' from client with ID='%d' (%s)".formatted(
                        ((Message) o).text, c.getID(), c.getRemoteAddressTCP()));

                    // Forward the message to other clients
                    sendMessageToAllExcept(c.getID(),
                        "#%d: %s".formatted(c.getID(), ((Message) o).text));
                }
            }
        });

        server.bind(Network.TCP_PORT);
        server.start();
    }

    private void sendMessageTo(int clientId, String text) {
        Message msg = new Message();
        msg.text = text;
        server.sendToTCP(clientId, msg);
    }

    private void sendMessageToAllExcept(int clientId, String text) {
        Message msg = new Message();
        msg.text = text;
        server.sendToAllExceptTCP(clientId, msg);
    }
}
