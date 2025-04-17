package ee.taltech.examplegame.server.listener;

public class CharacterSelectionMessageSender extends Thread {

    private CharacterSelectionMessageListener characterSelectionMessageListener;

    public CharacterSelectionMessageSender(CharacterSelectionMessageListener characterSelectionMessageListener) {
        this.characterSelectionMessageListener = characterSelectionMessageListener;
    }

    @Override
    public void run() {
        super.run();
        try {
            while (true) {
                characterSelectionMessageListener.sendLobbyDataToClients();
                Thread.sleep(1 * 1000);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

}
