package ee.taltech.examplegame.server.game.object;

import ee.taltech.examplegame.server.Ai.AStar;
import ee.taltech.examplegame.server.game.GameInstance;
import lombok.Getter;
import message.dto.aiBotState;
import java.util.List;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * The type Ai bot.
 */
@Getter
public class aiBot {
    private static int currentId = 0;
    private final int netId;
    private final GameInstance game;
    private final ReentrantLock positionLock = new ReentrantLock();
    private final List<Player> players;

    private float x;
    private float y;
    private List<AStar.Node> path;
    private int[][] navigationMap;
    private long lastUpdateTime;
    private final int movementIntervalMs = 300; // Update every 100ms
    private AStar.Node currentNode;
    private final float MINUS_MOVEMENT_COORDINATE = -0.45f;
    private final float PLUS_MOVEMENT_COORDINATE = 0.45f;
    private float targetX = x;
    private float targetY = y;
    private float speed = 2f;

    /**
     * Instantiates a new Ai bot.
     *
     * @param x       the x
     * @param y       the y
     * @param game    the game
     * @param map     the map
     * @param players the players
     */
    public aiBot(float x, float y, GameInstance game, int[][] map, List<Player> players) {
        this.x = x;
        this.y = y;
        this.game = game;
        this.netId = currentId++;
        this.navigationMap = transpose(map);
        this.lastUpdateTime = System.currentTimeMillis();
        this.players = players;
    }


    /**
     * Update.
     */
    public void moveThread() {
        AStar aStar = new AStar(navigationMap);

        Runnable botRunnable = () -> {
            if (path == null || path.isEmpty()) {
                int xCur = (int) (players.getFirst().getX() / 32);
                int yCur = (int) (players.getFirst().getY() / 32);
                int aiX = (int) (x / 32f);
                int aiY = (int) ((y) / 32f);
                if (navigationMap[yCur][xCur] == 0) {
                    path = aStar.findPath(xCur, yCur, aiX, aiY);;
                } else {
                    System.out.println("Current player position is not walkable.");
                }
            } else {
                System.out.println(4);
                AStar.Node node = path.get(0);
                path.remove(0);
                this.x = node.x * 32;
                this.y = node.y * 32;
            }
        };

        ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);
        executorService.scheduleAtFixedRate(botRunnable, 2000, 300, TimeUnit.MILLISECONDS);
    }


    private void moveAI(float moveX, float moveY) {
        this.x += moveX;
        this.y += moveY;
    }

    /**
     * Generates a path for the AI.
     */
    private void generateNewPath() {
        int targetX, targetY;
        int attempts = 0;
        final int maxAttempts = 10;
        int tileSize = 32;

        do {
            float playerX = players.getFirst().getX() + 16;
            float playerY = players.getFirst().getY() + 16;

            // Convert to tile coords and clamp safely
            targetX = Math.min(Math.max((int)((playerX + tileSize) / tileSize), 0), navigationMap[0].length - 1);
            targetY = Math.min(Math.max((int)((playerY + tileSize) / tileSize), 0), navigationMap.length - 1);

            attempts++;
            if (attempts > maxAttempts) {
                System.out.println("Failed to find a valid target after " + maxAttempts + " tries.");
                return;
            }

        } while ((navigationMap[targetY][targetX] != 0 || (targetX == (int)x && targetY == (int)y)));

        int startX = (int)(x / tileSize);
        int startY = (int)(y / tileSize);
        this.path = new AStar(navigationMap).findPath(startX, startY, targetX, targetY);
        // TESTING
//        System.out.println("x " + x + "y " + y);
//        if (this.path == null) {
//            System.out.println("A* returned null path from " + (int)x + "," + (int)y + " to " + targetX + "," + targetY);
//        } else {
//            System.out.println("Path found: " + this.path);
//        }
    }

    /**
     * Thread-safe state snapshot
     *
     * @return the state
     */
    public aiBotState getState() {
        aiBotState state = new aiBotState();
        state.setId(netId);
        state.setX(x);
        state.setY(y);
        return state;
    }

    /**
     * Flips the map the right way.
     * @param map map of collisions
     * @return correct map
     */
    private int[][] transpose(int[][] map) {
        int[][] transposed = new int[map[0].length][map.length];
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[0].length; x++) {
                transposed[x][y] = map[y][x];
            }
        }
        return transposed;
    }
}
