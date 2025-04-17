package ee.taltech.examplegame.server.game;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.minlog.Log;
import ee.taltech.examplegame.server.TMXLoaders.HijackedTmxLoader;
import ee.taltech.examplegame.server.TMXLoaders.MyServer;
import ee.taltech.examplegame.server.game.object.Bullet;
import ee.taltech.examplegame.server.game.object.Player;
import ee.taltech.examplegame.server.game.object.Monster;
import ee.taltech.examplegame.server.game.object.aiBot;
import ee.taltech.examplegame.server.lobby.Lobby;


import java.time.Duration;
import java.util.*;

import static constant.Constants.GAME_TICK_RATE;
import static constant.Constants.PLAYER_COUNT_IN_GAME;

/**
 * Represents the game logic and server-side management of the game instance.
 * Handles player connections, game state updates, bullet collisions, and communication with clients.
 * <p>
 * This class extends {@link Thread} because the game loop needs to run continuously
 * in the background, independent of other server operations. By running in a separate thread,
 * it ensures that the game state updates at a fixed tick rate without blocking other processes in the main server.
 */
public class GameInstance extends Thread {

    private final Lobby server;
    private final BulletCollisionHandler collisionHandler = new BulletCollisionHandler();
    private final GameStateHandler gameStateHandler = new GameStateHandler();
    private final Map<Connection, Integer> selectedCharacters = new HashMap<>();

    private final Set<Connection> connections = new HashSet<>();  // Avoid a connection (player) joining the game twice
    private final List<Player> players = new ArrayList<>();
    private final World world;
    private List<Bullet> bullets = new ArrayList<>();
    private List<aiBot> aiBots = new ArrayList<>();
    private Monster monster = new Monster();
    private int[][] collisionMap;

    private TiledMap tiledMap;
    private MapLayer mapLayer;


    /**
     * Initializes the game instance.
     *
     * @param server Reference to ServerListener to call dispose() when the game is finished or all players leave.
     * @param selectedCharacters Connection of the first player and his id.
     */
    public GameInstance(Lobby server, Map<Connection, Integer> selectedCharacters) {
        this.server = server;
        this.world = new World(new Vector2(0, -100.8f), true);
        Log.info("GameInstance created");
        for (Connection conn : selectedCharacters.keySet()) {
            Player newPlayer = new Player(conn, this, selectedCharacters.get(conn), world);
            players.add(newPlayer);
            connections.add(conn);
        }
        if (hasEnoughPlayers()) {
            gameStateHandler.setAllPlayersHaveJoined(true);
        }

        Log.info(String.valueOf(server.getConnections()));
        initializeMap();
        initializeWorldEdgeCollision();
    }

    public void initializeWorldEdgeCollision() {
        float worldWidth = tiledMap.getProperties().get("width", Integer.class) * 32;  // Assuming tile width is 32
        float worldHeight = tiledMap.getProperties().get("height", Integer.class) * 30; // Assuming tile height is 20

        // Create the bounding box around the whole world
        float margin = 50f;  // Optional margin for boundary (to create a bit of space)
        createEdge(0, 0, worldWidth + margin, 20);  // Bottom edge
        createEdge(0, worldHeight + margin, worldWidth + margin, 0); // Top edge
        createEdge(0, 0, 0, worldHeight + margin); // Left edge
        createEdge(worldWidth + margin, 0, 0, worldHeight + margin); // Right edge
    }


    private void createEdge(float x, float y, float width, float height) {
        BodyDef bdef = new BodyDef();
        bdef.type = BodyDef.BodyType.StaticBody; // Static boundary

        bdef.position.set(x + width / 2, y + height / 2);  // Centering the body on the edge
        Body body = world.createBody(bdef);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(width / 2, height / 2); // Set width/height for boundary

        FixtureDef fdef = new FixtureDef();
        fdef.shape = shape;
        fdef.density = 0f;  // Static, no mass
        fdef.friction = 0f; // No friction for the boundary
        fdef.restitution = 0f; // No bounce

        body.createFixture(fdef);
        shape.dispose();  // Clean up shape after use
    }

    public void initializeMap() {
        this.tiledMap = getMap();
        this.mapLayer = tiledMap.getLayers().get("Collisions");

        int mapWidth = tiledMap.getProperties().get("width", Integer.class);
        int mapHeight = tiledMap.getProperties().get("height", Integer.class);
        int tileWidth = tiledMap.getProperties().get("tilewidth", Integer.class);
        int tileHeight = tiledMap.getProperties().get("tileheight", Integer.class);

        collisionMap = new int[mapWidth][mapHeight];

        for (MapObject tileObject : mapLayer.getObjects().getByType(MapObject.class)) {

            // 1. Create Body Definition
            BodyDef bdef = new BodyDef();
            bdef.type = BodyDef.BodyType.StaticBody;

            // 2. Calculate Position and Dimensions
            float x = (float) tileObject.getProperties().get("x");
            float y = (float) tileObject.getProperties().get("y");
            float width = tileObject.getProperties().get("width", Float.class);
            float height = tileObject.getProperties().get("height", Float.class);

//            bdef.position.set(x + width / 2, y + 40); tester_map positions
            bdef.position.set(x + width / 2, y + height / 2 + 12);


            System.out.println(bdef.position);

            // 3. Create Body and Shape
            Body body = world.createBody(bdef);
            PolygonShape shape = new PolygonShape();
            shape.setAsBox(width / 2 - 5, height / 2 + 12);

            // 4. Create Fixture Properly
            FixtureDef fdef = new FixtureDef();
            fdef.shape = shape;
            fdef.density = 1f;
            fdef.friction = 0.8f;
            fdef.restitution = 0f;

            Fixture fixture = body.createFixture(fdef);
            fixture.setUserData("ground"); // Existing line - keep this

            // 5. Cleanup shape immediately after use
            shape.dispose();

            int startX = (int)(x / tileWidth);
            int startY = (int)(y / tileHeight);
            int endX = (int)((x + width) / tileWidth);
            int endY = (int)((y + height) / tileHeight);

            for (int i = startX; i < endX; i++) {
                for (int j = startY; j < endY; j++) {
                    if (i >= 0 && j >= 0 && i < mapWidth && j < mapHeight) {
                        collisionMap[i][j] = 1; // mark as blocked
                    }
                }
            }
        }
        for (RectangleMapObject rectangleMapObject : mapLayer.getObjects().getByType(RectangleMapObject.class)) {
            Rectangle rectangle = rectangleMapObject.getRectangle();
            // 1. Create Body Definition
            BodyDef bdef = new BodyDef();
            bdef.type = BodyDef.BodyType.StaticBody;

            // 2. Calculate Position and Dimensions
            float x = (float) rectangleMapObject.getProperties().get("x");
            float y = (float) rectangleMapObject.getProperties().get("y");
            float width = rectangleMapObject.getProperties().get("width", Float.class);
            float height = rectangleMapObject.getProperties().get("height", Float.class);

//            bdef.position.set(x + width / 2, y + 40); tester_map positions
            bdef.position.set(x + width / 2, y + height / 2);


            System.out.println(bdef.position);

            // 3. Create Body and Shape
            Body body = world.createBody(bdef);
            PolygonShape shape = new PolygonShape();
            shape.setAsBox(width / 2, height / 2);

            // 4. Create Fixture Properly
            FixtureDef fdef = new FixtureDef();
            fdef.shape = shape;
            fdef.density = 1f;
            fdef.friction = 0.8f;
            fdef.restitution = 0.1f;

            Fixture fixture = body.createFixture(fdef);
            fixture.setUserData("ground"); // Existing line - keep this

            // 5. Cleanup shape immediately after use
            shape.dispose();

            int startX = (int)(x / tileWidth);
            int startY = (int)(y / tileHeight);
            int endX = (int)((x + width) / tileWidth);
            int endY = (int)((y + height) / tileHeight);

            for (int i = startX; i < endX; i++) {
                for (int j = startY; j < endY; j++) {
                    if (i >= 0 && j >= 0 && i < mapWidth && j < mapHeight) {
                        collisionMap[i][j] = 1; // mark as blocked
                    }
                }
            }
        }

        System.out.println("Body Count");
        System.out.println(world.getBodyCount());
    }

    public TiledMap getMap() {
        return new HijackedTmxLoader(new MyServer.MyFileHandleResolver())
            // Ubuntu: /home/ubuntu/iti0301-2021/Server/core/assets/DesertMap.tmx
            // Peeter's computer: C:/Users/37256/IdeaProjects/iti0301-2021/Server/core/assets/DesertMap.tmx
            // Your computer: Server/core/src/com/mygdx/game/World/DesertMap.tmx
            .load("level 1 v1Collisions.tmx");

    }

    public void addBullet(Bullet bullet) {
        this.bullets.add(bullet);
    }

    /**
     * Check if the game has the required number of players to start.
     */
    public boolean hasEnoughPlayers() {
        return connections.size() == 2;
    }

    public void removeConnection(Connection connection) {
        this.connections.remove(connection);
    }

    /**
     * Stops and disposes the current game instance, so a new one can be created with the same or new players.
     */
    private void disposeGame() {
        players.forEach(Player::dispose);  // remove movement and shooting listeners
        connections.clear();
        server.disposeGame();  // Sets the active game instance in main server to null
    }

    private void generateAiBots() {
        this.aiBots.add(new aiBot(80, 80, this, collisionMap, players));
    }

    /**
     * Game loop. Updates the game state, checks for collisions, and sends updates to clients.
     * The game loop runs until the game is stopped or no players remain.
     */
    @Override
    public void run() {
        boolean isGameRunning = true;
        generateAiBots();

        while (isGameRunning) {
            gameStateHandler.incrementGameTimeIfPlayersPresent();

            // Safely get all bot states
            aiBots.forEach(aiBot::update);

            // update bullets, check for collisions and remove out of bounds bullets
            bullets.forEach(Bullet::update);
            bullets = collisionHandler.handleCollisions(bullets, players, monster, aiBots);

            players.forEach(Player::updatePlayer);

            //Monster damage do
            collisionHandler.monsterDamage(players, monster);
            //players.forEach(Player::applyGravitation);


            float timeStep = 1 / 60f; // 60 updates per second
            int velocityIterations = 6; // Recommended for Box2D
            int positionIterations = 2; // Recommended for Box2D
            world.step(timeStep, velocityIterations, positionIterations);

            // construct gameStateMessage
            var gameStateMessage = gameStateHandler.getGameStateMessage(players, bullets, monster, aiBots);
            // send the state of current game to all connected clients
            connections.forEach(connection -> connection.sendUDP(gameStateMessage));




            // Monster follow player
            monster.follow(players.getFirst(), players.getLast());

            // If any player is dead, end the game
            if (players.stream().anyMatch(x -> x.getLives() == 0) || monster.getLives() == 0) {
                // Use TCP to ensure that the last gameStateMessage reaches all clients
                connections.forEach(connection -> connection.sendTCP(gameStateMessage));
                disposeGame();
                isGameRunning = false;
            }
            // If no players are connected, stop the game loop
            if (connections.isEmpty()) {
                Log.info("No players connected, stopping game loop.");
                disposeGame();
                isGameRunning = false;
            }

            try {
                // We don't want to update the game state every millisecond, that would be
                // too much for the server to handle. So a tick rate is used to limit the
                // amount of updates per second.
                Thread.sleep(Duration.ofMillis(1000 / GAME_TICK_RATE));
            } catch (InterruptedException e) {
                Log.error("Game loop sleep interrupted", e);
            }
        }
    }
}
