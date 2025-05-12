package ee.taltech.examplegame.server.game.object;

import ee.taltech.examplegame.server.Ai.AStar;
import ee.taltech.examplegame.server.game.GameInstance;
import lombok.Getter;
import message.dto.Direction;
import message.dto.aiBotState;

import java.util.Arrays;
import java.util.List;

import java.util.concurrent.locks.ReentrantLock;

import static constant.Constants.MONSTER_HEIGHT_IN_PIXELS;
import static constant.Constants.MONSTER_LIVES_COUNT;
import static constant.Constants.MONSTER_WIDTH_IN_PIXELS;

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
    private int lives = MONSTER_LIVES_COUNT;
    private List<AStar.Node> bestPath;
    private int[][] navigationMap;
    private long lastUpdateTime;
    private final int movementIntervalMs = 300; // Update every 100ms
    private AStar.Node currentNode;
    private final float stepSize = 0.5f; // pixels per second
    private float targetX = -1;
    private float targetY = -1;
    private static final long MOVE_DELAY = 500; // Move every 2 seconds
    private static final long SHOOT_DELAY = 500;
    private long lastMoveTime = 0;
    private long lastShootTime = 0;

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
        this.navigationMap = map;
        System.out.println(Arrays.deepToString(navigationMap));
        this.lastUpdateTime = System.currentTimeMillis();
        this.players = players;
    }


    /**
     * Update.
     */
    public void moveThread() {
        AStar aStar = new AStar(navigationMap);
        long currentTime = System.currentTimeMillis(); // Get current time in milliseconds

        // Handle movement logic
            if (bestPath == null || bestPath.isEmpty()) {
                int aiX = (int) (x / 32f);
                int aiY = (int) (y / 32f);
                int tileSize = 32;
                int shortestLength = Integer.MAX_VALUE;

                for (Player player : players) {
                    int playerX = (int) (player.getX() / tileSize);
                    int playerY = (int) ((player.getY() + 16) / tileSize);

                    // Skip invalid target
                    if (navigationMap[playerY][playerX] != 0) continue;

                    List<AStar.Node> potentialPath = aStar.findPath(playerX, playerY, aiX, aiY);

                    if (potentialPath != null && potentialPath.size() < shortestLength) {
                        shortestLength = potentialPath.size();
                        bestPath = potentialPath;
                    }
            }
            } else {
                if (targetX == -1 && targetY == -1 && !bestPath.isEmpty()) {
                    AStar.Node node = bestPath.remove(0);
                    targetX = node.x * 32;
                    targetY = node.y * 32;
                }

                float dx = targetX - x;
                float dy = targetY - y;
                float distance = (float) Math.sqrt(dx * dx + dy * dy);

                if (distance < stepSize) {
                    x = targetX;
                    y = targetY;
                    targetX = -1;
                    targetY = -1;
                } else {
                    float vx = (dx / distance) * stepSize;
                    float vy = (dy / distance) * stepSize;

                    x += vx;
                    y += vy;
                }
            }

        // Handle shooting logic
        if (currentTime - lastShootTime >= SHOOT_DELAY) {
            lastShootTime = currentTime; // Update last shoot time
            shoot(); // Call shoot method
        }
    }

    public void shoot() {
            for (Player player : players) {
                float playerX = player.getX();
                float playerY = player.getY();

                if (Math.abs(playerY - y) < 16) { // Check if both are at the same Y level or close enough
                    if (playerX > x) {
                        System.out.println("SHOOTING RIGHT");
                        game.addBullet(new Bullet(x + MONSTER_WIDTH_IN_PIXELS / 2, y + MONSTER_HEIGHT_IN_PIXELS / 2, Direction.RIGHT, 1000));
                    } else if (playerX < x) {
                        System.out.println("SHOOTING LEFT");
                        game.addBullet(new Bullet(x + MONSTER_WIDTH_IN_PIXELS / 2, y + MONSTER_HEIGHT_IN_PIXELS / 2, Direction.LEFT, 1000));
                    }
                }

                // Vertical shooting (same X level)
                if (Math.abs(playerX - x) < 16) { // Check if both are at the same X level or close enough
                    if (playerY > y) {
                        System.out.println("SHOOTING UP");
                        game.addBullet(new Bullet(x + MONSTER_WIDTH_IN_PIXELS / 2, y + MONSTER_HEIGHT_IN_PIXELS / 2, Direction.UP, 1000));
                    } else if (playerY < y) {
                        System.out.println("SHOOTING DOWN");
                        game.addBullet(new Bullet(x + MONSTER_WIDTH_IN_PIXELS / 2, y + MONSTER_HEIGHT_IN_PIXELS / 2, Direction.DOWN, 1000));
                    }
                }
            }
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
        state.setLives(lives);
        return state;
    }

    public void tookDamage() {
        lives--;
    }
}
