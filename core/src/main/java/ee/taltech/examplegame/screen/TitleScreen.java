package ee.taltech.examplegame.screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import ee.taltech.examplegame.network.ServerConnection;
import message.GameJoinMessage;

import static ee.taltech.examplegame.component.ButtonComponents.getButton;

/**
 * TitleScreen represents the main menu of the game, where players can choose to start the game or exit.
 * It listens for user input and directs user to different screens, for example TitleScreen -> GameScreen.
 */
public class TitleScreen extends ScreenAdapter {
    private final Stage stage;
    private final Texture backgroundTexture;

    public TitleScreen(Game game) {
        stage = new Stage();

        // NB! important line - will make the stage listen for user input
        // For example when this is not set no hover or click events will be triggered
        Gdx.input.setInputProcessor(stage);

        // Load background
        backgroundTexture = new Texture(Gdx.files.internal("menu_bg.png"));
        Image backgroundImage = new Image(new TextureRegionDrawable(backgroundTexture));
        backgroundImage.setFillParent(true); // Ensure that the background fills the entire screen.
        stage.addActor(backgroundImage); // Add the background first.

        // menu buttons
        var startButton = getButton(16, "Start", () -> {
            // send a message to the server that the player wants to join the game
            ServerConnection.getInstance().getClient().sendTCP(new GameJoinMessage());
            game.setScreen(new GameScreen(game));
        });
        var exitButton = getButton(16, "Design", () -> Gdx.app.exit());

        var designCharacterButton = getButton(16, "Exit", () -> {
            game.setScreen(new DesignCharacterScreen(game));
        });

        var designCharacterButton = getButton(20, "Design character", () -> {
            game.setScreen(new DesignCharacterScreen(game));
        });

        // positioning the buttons. you can think of the following as a table (or flexbox) in HTML
        var table = new Table();
        table.setFillParent(true);
        table.add(startButton).padBottom(20);
        table.row();
        table.add(exitButton).padBottom(20);;
        table.row();
        table.add(designCharacterButton);

        stage.addActor(table);
    }

    /**
     * Renders the TitleScreen, clearing it and drawing the buttons.
     *
     * @param delta time since last frame.
     */
    @Override
    public void render(float delta) {
        super.render(delta);
        // clear the screen
        Gdx.gl.glClearColor(192 / 255f, 192 / 255f, 192 / 255f, 1); // to get that win 95 look
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // draw the buttons
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);

        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        super.dispose();
        stage.dispose();
        backgroundTexture.dispose(); // Ensure that the texture is freed from memory.
    }
}
