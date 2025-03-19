package message;

import java.util.Map;

public class LobbyDataMessage {
    // lobby id -> lobby nimi
    public Map<Integer, String> lobbies;
    // lobby id -> kaart (või muu teave)
    public Map<Integer, String> maps;
    // lobby id -> mängijate arv
    public Map<Integer, Integer> playerCount;
    // lobby id -> maksimaalne mängijate arv
    public Map<Integer, Integer> maxPlayers;
}
