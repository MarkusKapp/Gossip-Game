package ee.taltech.examplegame.server.game.object;

import message.dto.PlayerState;
import message.dto.aiBotState;

public class aiBot {

    private static int currendId = 0;

    private static void incrementNextId() {
        currendId++;
    }

    private final int netId;
    private float x;
    private float y;

    public aiBot(float x, float y) {
        this.x = x;
        this.y = y;
        this.netId = currendId;
        incrementNextId();
        this.moveThread();
    }

    public void moveThread() {

    }

    public aiBotState getState() {
        aiBotState aiBotState = new aiBotState();
        aiBotState.setId(netId);
        aiBotState.setX(x);
        aiBotState.setY(y);
        return aiBotState;
    }
}
