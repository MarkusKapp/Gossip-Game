package ee.taltech.examplegame.screen;

// siin saadab sõnumi serverile

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

import static ee.taltech.examplegame.component.ButtonComponents.getButton;

public class LobbySelectionScreen extends ScreenAdapter {
    private final Stage stage;

    public LobbySelectionScreen(Game game) {
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);

        // lobby buttons
        var joinLobbyButton = getButton(16, "Join", () -> {
            game.setScreen(new LobbyScreen(game));
        });

        var goBackButton = getButton(16, "Back", () -> {
            game.setScreen(new TitleScreen(game));
        });

        var table = new Table();
        table.setFillParent(true);
        table.add(joinLobbyButton).padBottom(20);
        table.row();
        table.add(goBackButton);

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

        // stage.getViewport().update(width, height, true);
    }
}
