package ee.taltech.examplegame.server.listener;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import message.CharacterSelectionMessage;
import message.LobbyDataMessage;

public class CharacterSelectionMessageListener extends Listener {


    public CharacterSelectionMessageListener() {
    }

    @Override
    public void received(Connection connection, Object object) {
        super.received(connection, object);
        if (object instanceof CharacterSelectionMessage characterMsg) {
            int selectedCharacterId = characterMsg.getId();
            System.out.println("Vastuvõetud character selection: " + selectedCharacterId + " ühenduse ID-ga: " + connection.getID());
        }
    }
}
