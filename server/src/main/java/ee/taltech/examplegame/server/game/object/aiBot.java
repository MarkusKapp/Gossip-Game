package ee.taltech.examplegame.server.game.object;

import ee.taltech.examplegame.server.Ai.AStar;
import ee.taltech.examplegame.server.game.GameInstance;
import lombok.Getter;
import message.dto.aiBotState;
import java.util.List;
import java.util.Random;
import java.util.concurrent.locks.ReentrantLock;

@Getter
public class aiBot {
    private static int currentId = 0;
    private final int netId;
    private final GameInstance game;
    private final ReentrantLock positionLock = new ReentrantLock();

    private float x;
    private float y;
    private List<AStar.Node> path;
    private int[][] navigationMap;
    private long lastUpdateTime;
    private final int movementIntervalMs = 10; // Update every 300ms

    public aiBot(float x, float y, GameInstance game, int[][] map) {
        this.x = x;
        this.y = y;
        this.game = game;
        this.netId = currentId++;
        this.navigationMap = map;
        this.lastUpdateTime = System.currentTimeMillis();
    }

    /**
     * Updates the bot's position (call this from game loop)
     * @return true if position changed
     */
    public boolean update() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime < movementIntervalMs) {
            return false;
        }

        positionLock.lock();
        try {
            lastUpdateTime = currentTime;

            if (path == null || path.isEmpty()) {
                generateNewPath();
                return false;
            }

            AStar.Node nextNode = path.remove(0);
            this.x = nextNode.x;
            this.y = nextNode.y;
            return true;

        } finally {
            positionLock.unlock();
        }
    }

    private void generateNewPath() {
        Random rand = new Random();
        int targetX, targetY;

        do {
            targetX = rand.nextInt(navigationMap[0].length);
            targetY = rand.nextInt(navigationMap.length);
        } while (navigationMap[targetY][targetX] != 0 ||
            (targetX == (int)x && targetY == (int)y));

        this.path = new AStar(navigationMap).findPath((int)y, (int)x, targetX, targetY);
        System.out.println(path);
    }

    /**
     * Thread-safe state snapshot
     */
    public aiBotState getState() {
        aiBotState state = new aiBotState();
        state.setId(netId);
        state.setX(x);
        state.setY(y);
        return state;
    }
}
