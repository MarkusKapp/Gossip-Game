package ee.taltech.examplegame.server.game.object;

import com.badlogic.gdx.math.Vector2;
import ee.taltech.examplegame.server.Ai.AStar;
import ee.taltech.examplegame.server.game.GameInstance;
import lombok.Getter;
import message.dto.Direction;
import message.dto.aiBotState;

import java.util.Arrays;
import java.util.List;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import static constant.Constants.MONSTER_HEIGHT_IN_PIXELS;
import static constant.Constants.MONSTER_LIVES_COUNT;
import static constant.Constants.MONSTER_WIDTH_IN_PIXELS;
import static constant.Constants.PLAYER_HEIGHT_IN_PIXELS;
import static constant.Constants.PLAYER_WIDTH_IN_PIXELS;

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
        this.navigationMap = transpose(map);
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
        if (currentTime - lastMoveTime >= MOVE_DELAY) {
            lastMoveTime = currentTime; // Update last move time

            if (path == null || path.isEmpty()) {
                int xCur = (int) (players.getFirst().getX() / 32f);
                int yCur = (int) ((players.getFirst().getY() + 16) / 32f);
                int aiX = (int) (x / 32f);
                int aiY = (int) (y / 32f);

                if (navigationMap[yCur][xCur] == 0) {
                    path = aStar.findPath(xCur, yCur, aiX, aiY);
                } else {
                    System.out.println("Current player position is not walkable.");
                }
            } else {
                AStar.Node node = path.get(0);
                path.remove(0);
                x = node.x * 32;
                y = node.y * 32;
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
