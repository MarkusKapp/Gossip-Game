package ee.taltech.examplegame.server.lobby;

import com.esotericsoftware.kryonet.Connection;
import ee.taltech.examplegame.server.game.GameInstance;

import java.util.ArrayList;
import java.util.List;

public class Lobby {
    private final List<Connection> connections;
    private final int lobbySize;
    private static int id = 1;
    private final int lobbyId;
    private GameInstance game;


    public List<Connection> getConnections() {
        return connections;
    }

    public Lobby(int lobbySize) {
        this.connections = new ArrayList<>();
        this.lobbyId = id++;
        this.lobbySize = lobbySize;
    }

    public void addConnection(Connection connection) {
        if (game == null) {
            game = new GameInstance(this, connection);  // Create a new game instance for the first player (connection)
            game.start();  // Start the Thread, which contains the main game loop
        } else {
            game.addConnection(connection);  // Add a second player (connection) if there is enough room in the game
        }
    }

    public void removeConnection(Connection connection) {
        connections.remove(connection);
        if (game != null) {
            game.removeConnection(connection);
        }
    }

    public void disposeGame() {
        this.game = null;
    }

    public int getLobbyId() {
        return this.lobbyId;
    }

    public int getLobbySize() {
        return this.lobbySize;
    }


    public int getCurrentPlayerCount() {
        return this.connections.size();
    }
}
