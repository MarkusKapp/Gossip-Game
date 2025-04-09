package ee.taltech.examplegame.server.lobby;

import com.esotericsoftware.kryonet.Connection;
import ee.taltech.examplegame.server.game.GameInstance;
import ee.taltech.examplegame.server.listener.CharacterSelectionMessageListener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Lobby {
    private final Set<Connection> connections;

    public int getLobbySize() {
        return lobbySize;
    }

    private final int lobbySize;
    private static int id = 0;
    private final int lobbyId;
    private GameInstance game;


    public Set<Connection> getConnections() {
        return connections;
    }

    public Lobby(int lobbySize) {
        this.connections = new HashSet<>();
        this.lobbyId = id++;
        this.lobbySize = lobbySize;
    }

    public void addConnection(Connection connection) {
        if (connections.size() >= lobbySize) {
            connection.sendTCP("Lobby is full");
            return;
        }
        connection.addListener(new CharacterSelectionMessageListener());
        connections.add(connection);
        if (connections.size() == lobbySize) {
            List<Connection> connectionList = new ArrayList<>(connections);
            game = new GameInstance(this, connectionList);
            game.start();
        } else {
            connection.sendTCP("Waiting for more players...");
        }
    }

    public void removeConnection(Connection connection) {
        connections.remove(connection);
        if (game != null) {
            game.removeConnection(connection);
        }
    }

    public void disposeGame() {
        game = null;
    }

    public int getLobbyId() {
        return lobbyId;
    }


    public int getCurrentPlayerCount() {
        return connections.size();
    }
}
