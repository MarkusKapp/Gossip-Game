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
import com.badlogic.gdx.utils.viewport.Viewport;
import com.esotericsoftware.kryonet.Client;
import ee.taltech.examplegame.game.Arena;
import ee.taltech.examplegame.game.GameStateManager;
import ee.taltech.examplegame.game.Player;
import ee.taltech.examplegame.game.PlayerInputManager;
import ee.taltech.examplegame.screen.overlay.Hud;
import message.GameStateMessage;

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

    public GameScreen(Game game, Client client) {
        this.game = game;
        this.client = client;
        gameStateManager = new GameStateManager();
        playerInputManager = new PlayerInputManager();

        spriteBatch = new SpriteBatch();
        arena = new Arena();
        hud = new Hud(spriteBatch);

        camera = new OrthographicCamera();
        viewport = new FitViewport(800, 400, camera);

        mapLoader = new TmxMapLoader();
        map = mapLoader.load("level 1 v1.tmx");
        renderer = new OrthogonalTiledMapRenderer(map, 1);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        Gdx.gl.glClearColor(192 / 255f, 192 / 255f, 192 / 255f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Update camera position to follow the player
        Player player = arena.getPlayer();
        if (player != null) {
            float playerX = player.getX();
            float playerY = player.getY();
            camera.position.set(playerX, playerY, 0);
        }
        camera.update();

        renderer.setView(camera);
        renderer.render();

        playerInputManager.handleMovementInput();
        playerInputManager.handleShootingInput();
        handleScreenNavigation(game);

        GameStateMessage currentGameState = gameStateManager.getLatestGameStateMessage();
        arena.update(currentGameState);
        hud.update(currentGameState);

        spriteBatch.setProjectionMatrix(camera.combined);

        spriteBatch.begin();
        arena.render(spriteBatch);
        spriteBatch.end();

        hud.render();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    private void handleScreenNavigation(Game game) {
        if (Gdx.input.isKeyPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new TitleScreen(game, client));
        }
    }
}
