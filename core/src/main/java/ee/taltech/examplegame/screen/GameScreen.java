package ee.taltech.examplegame.screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.viewport.FitViewport;
import ee.taltech.examplegame.game.Arena;
import ee.taltech.examplegame.game.Box2DWorldGenerator;
import ee.taltech.examplegame.game.GameStateManager;
import ee.taltech.examplegame.game.Player;
import ee.taltech.examplegame.game.PlayerInputManager;
import ee.taltech.examplegame.game.WorldContactListener;
import ee.taltech.examplegame.screen.overlay.Hud;
import message.GameStateMessage;

import static ee.taltech.examplegame.game.Box2DWorldGenerator.PPM;

public class GameScreen extends ScreenAdapter {

    private final Game game;
    private final GameStateManager gameStateManager;
    private final PlayerInputManager playerInputManager;

    private final SpriteBatch spriteBatch;
    private final Arena arena;
    private final Hud hud;

    //private final TiledDemo tiledDemo;
    public static OrthographicCamera camera;
    private final FitViewport viewport;
    private final TmxMapLoader mapLoader;
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;

    //Physics and gravity
    private final World world;
    private final Box2DDebugRenderer b2dr;
    private final Box2DWorldGenerator worldGen;


    /**
     * Initialize new GameScreen, where the main gameplay happens.
     *
     * @param game Current game instance, used for navigating between screens, for example GameScreen -> TitleScreen
     */
    public GameScreen(Game game) {
        this.game = game;
        gameStateManager = new GameStateManager();  // receives game state from the server
        playerInputManager = new PlayerInputManager();  // listens for user input and sends it to the server

        spriteBatch = new SpriteBatch();  // where all the content is rendered
        Vector2 gravity = new Vector2(0, -9.8f); // Gravity pulling downwards
        world = new World(new Vector2(0, -10), true); //GRAVITY
        arena = new Arena(world);  // manages players and bullets
        hud = new Hud(spriteBatch);  // info overlay


        // COLLISIONS HOLD UP GUYS ITS HAPPENING AND GONNA WORK FO SHO

        world.setContactListener(new WorldContactListener());

        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        this.viewport = new FitViewport(800,400, camera);
        this.mapLoader = new TmxMapLoader();
        this.map = mapLoader.load("tester_map.tmx");
        this.renderer = new OrthogonalTiledMapRenderer(map, 1);


        //Physics

        this.b2dr = new Box2DDebugRenderer();
        this.worldGen = new Box2DWorldGenerator(world, map);
    }


    /**
     * Render a new frame.
     *
     * @param delta time since rendering the previous frame
     */
    @Override
    public void render(float delta) {
        super.render(delta);
        // clear the screen
        Gdx.gl.glClearColor(192 / 255f, 192 / 255f, 192 / 255f, 1); // to get that win 95 look
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
//

        playerInputManager.handleMovementInput(); // send player movement info to server
        playerInputManager.handleShootingInput(); // send player shooting info to server
        handleScreenNavigation(game); // ESC - navigate back to Title screen
//
        GameStateMessage currentGameState = gameStateManager.getLatestGameStateMessage();
        arena.update(currentGameState);  // update players' and bullets' positions
        hud.update(currentGameState);  // update info overlay time, lives etc


        camera.update();
        float timeStep = 1 / 60f; // 60 updates per second
        int velocityIterations = 6; // Recommended for Box2D
        int positionIterations = 2; // Recommended for Box2D
        world.step(timeStep, velocityIterations, positionIterations);
        renderer.setView(camera);
        renderer.render();


        spriteBatch.setProjectionMatrix(camera.combined);

        // render players and bullets onto the screen
        spriteBatch.begin();
        arena.render(spriteBatch);  // all spriteBatch rendering should occur between .begin() and .end()
        for (MapObject object : map.getLayers().get("Collisions").getObjects().getByType(TiledMapTileMapObject.class)) {
            TiledMapTileMapObject tileObject = (TiledMapTileMapObject) object;

            if (tileObject.getTile() != null) {
                TextureRegion region = tileObject.getTile().getTextureRegion();

                if (region == null) {
                    System.out.println("No texture region at (" + tileObject.getX() + ", " + tileObject.getY() + ")");
                    continue; // Skip empty tiles
                }

                float x = tileObject.getX(); // Scale correctly
                float y = tileObject.getY();
                float width = region.getRegionWidth();
                float height = region.getRegionHeight();

                // Flip Y-axis for LibGDX coordinates
                spriteBatch.draw(region, x, y, width, height);
            }
        }

        spriteBatch.end();
        b2dr.render(world, camera.combined);


        hud.render(); // render the HUD last to ensure it appears on top of all other content


    }

    private void handleScreenNavigation(Game game) {
        // navigate to TitleScreen
        if (Gdx.input.isKeyPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new TitleScreen(game));
        }
    }
}
