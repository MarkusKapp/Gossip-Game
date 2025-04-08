package ee.taltech.examplegame.screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.esotericsoftware.kryonet.Client;
import ee.taltech.examplegame.game.Arena;
import ee.taltech.examplegame.game.GameStateManager;
import ee.taltech.examplegame.game.Player;
import ee.taltech.examplegame.game.PlayerInputManager;
import ee.taltech.examplegame.network.ServerConnection;
import ee.taltech.examplegame.screen.overlay.Hud;
import message.GameJoinMessage;
import message.GameStateMessage;
import message.LobbyLeaveMessage;

import static constant.Constants.ARENA_UPPER_BOUND_X;
import static constant.Constants.ARENA_UPPER_BOUND_Y;

public class GameScreen extends ScreenAdapter {

    private final Game game;
    private final GameStateManager gameStateManager;
    private final PlayerInputManager playerInputManager;

    private final SpriteBatch spriteBatch;
    private final Arena arena;
    private final Hud hud;

    public static OrthographicCamera camera;
    private final Viewport viewport;
    private final TmxMapLoader mapLoader;
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final Client client;
    private Player localPlayer;

    // Camera smoothing variables
    private static final float CAMERA_LERP_FACTOR = 0.1f; // Adjust this value (0.1 = 10% movement per frame)
    private static final float PLAYER_CAMERA_OFFSET_X = 16f;
    private static final float PLAYER_CAMERA_OFFSET_Y = 16f;

    public GameScreen(Game game, Client client) {
        this.game = game;
        this.client = client;
        gameStateManager = new GameStateManager();
        playerInputManager = new PlayerInputManager();

        spriteBatch = new SpriteBatch();
        arena = new Arena();
        hud = new Hud(spriteBatch);

        camera = new OrthographicCamera();
        viewport = new StretchViewport(800, 460, camera);

        mapLoader = new TmxMapLoader();
        map = mapLoader.load("level 1 v1.tmx");
        renderer = new OrthogonalTiledMapRenderer(map, 1);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        Gdx.gl.glClearColor(192 / 255f, 192 / 255f, 192 / 255f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Handle input and update game state first
        playerInputManager.handleMovementInput();
        playerInputManager.handleShootingInput();
        handleScreenNavigation(game);

        // Get current game state and update arena
        GameStateMessage currentGameState = gameStateManager.getLatestGameStateMessage();
        arena.update(currentGameState);
        hud.update(currentGameState);

        // Leiab lokaalse playeri keda jälitada
        if (localPlayer == null) {
            localPlayer = arena.getPlayers().stream()
                .filter(p -> p.getId() == client.getID())
                .findFirst()
                .orElse(null);

            if (localPlayer != null) {
                localPlayer.setLocalPlayer(true);
            }
        }

        // Kaamera jälitab playerit
        if (localPlayer != null) {
            float targetX = localPlayer.getX() + PLAYER_CAMERA_OFFSET_X;
            float targetY = localPlayer.getY() + PLAYER_CAMERA_OFFSET_Y;

            // Teeb natuke ühtlasemaks
            float adjustedLerp = CAMERA_LERP_FACTOR * Math.min(delta * 60f, 1f);
            camera.position.x += (targetX - camera.position.x) * adjustedLerp;
            camera.position.y += (targetY - camera.position.y) * adjustedLerp;

            keepCameraInBounds();
        }
        camera.update();

        // Render everything with updated positions
        renderer.setView(camera);
        renderer.render();

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        arena.render(spriteBatch);
        spriteBatch.end();

        hud.render();
    }

    /**
     * Kaamera näitab nüüd ainult arenat (ei näita väljaspoolt)
     * Võtab info Constantidest shared kaustas (praegu hard coded)
     */
    private void keepCameraInBounds() {
        float halfViewportWidth = camera.viewportWidth / 2;
        float halfViewportHeight = camera.viewportHeight / 2;

        // X-axis bounds (working correctly)
        camera.position.x = Math.max(halfViewportWidth,
            Math.min(ARENA_UPPER_BOUND_X - halfViewportWidth,
                camera.position.x));

        // Y-axis bounds (fixed implementation)
        camera.position.y = Math.max(halfViewportHeight,
            Math.min(ARENA_UPPER_BOUND_Y - halfViewportHeight,
                camera.position.y));
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    private void handleScreenNavigation(Game game) {
        if (Gdx.input.isKeyPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new TitleScreen(game, client));
            ServerConnection.getInstance().getClient().sendTCP(new LobbyLeaveMessage());
        }
    }
}
