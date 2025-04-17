package ee.taltech.examplegame.server.lobby;

import com.esotericsoftware.kryonet.Connection;
import ee.taltech.examplegame.server.game.GameInstance;
import ee.taltech.examplegame.server.listener.CharacterSelectionMessageListener;
import message.SelectedCharacterMessage;

import java.util.*;
import java.util.HashSet;
import java.util.Set;

public class Lobby {
    private final Set<Connection> connections;
    private Map<Connection, Integer> selectedCharacters = new HashMap<>();

    public void addCharacterSelection(Connection connection, int characterId) {
        if (selectedCharacters.containsValue(characterId)) {
            System.out.print("tegelane juba valitud");
            connection.sendTCP("Valitud tegelane (" + characterId + ") on juba hõivatud. Palun vali teine tegelane.");
            return;
        }
        selectedCharacters.put(connection, characterId);
        connection.sendTCP("Teie tegelane (" + characterId + ") on edukalt valitud.");

        List<Integer> chosenIds = new ArrayList<>(selectedCharacters.values());
        SelectedCharacterMessage msg = new SelectedCharacterMessage(chosenIds);
        for (Connection c : connections) {
            c.sendTCP(msg);
        }

        if (selectedCharacters.size() == 2) {
            game = new GameInstance(this, selectedCharacters);
            game.start();
        }
    }

    public Map<Connection, Integer> getSelectedCharacters() {
        return selectedCharacters;
    }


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
        connection.addListener(new CharacterSelectionMessageListener(this));
        connections.add(connection);

        if (!selectedCharacters.isEmpty()) {
            List<Integer> alreadyChosen = new ArrayList<>(selectedCharacters.values());
            SelectedCharacterMessage snapshotMsg = new SelectedCharacterMessage(alreadyChosen);
            connection.sendTCP(snapshotMsg);   // <- send to *this* connection only
        }

        if (selectedCharacters.size() == lobbySize) {
            game = new GameInstance(this, selectedCharacters);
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
