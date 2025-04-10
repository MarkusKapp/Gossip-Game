package ee.taltech.examplegame.screen;


import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import ee.taltech.examplegame.network.ServerConnection;
import message.CharacterSelectionMessage;
import message.GameJoinMessage;
import message.LobbyLeaveMessage;

import static ee.taltech.examplegame.component.ButtonComponents.getButton;

public class LobbyScreen extends ScreenAdapter {
    private final Stage stage;
    private final Client client;

    public LobbyScreen(Game game, Client client) {
        this.client = client;
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);

        var chooseCharacter1Button = getButton(16, "Char1", () -> {
            ServerConnection.getInstance().getClient().sendTCP(new CharacterSelectionMessage(1));
        });
        var chooseCharacter2Button = getButton(16, "Char2", () -> {
            ServerConnection.getInstance().getClient().sendTCP(new CharacterSelectionMessage(2));
        });

        var startGameButton = getButton(16, "Start game", () -> {
            ServerConnection.getInstance().getClient().sendTCP(new GameJoinMessage());
            game.setScreen(new GameScreen(game, client));
        });

        var goBackButton = getButton(16, "Back", () -> {
            game.setScreen(new LobbySelectionScreen(game, client));
            ServerConnection.getInstance().getClient().sendTCP(new LobbyLeaveMessage());
        });

        var table = new Table();
        table.setFillParent(true);
        table.add(chooseCharacter1Button).padBottom(20);
        table.row();
        table.add(chooseCharacter2Button).padBottom(20);
        table.row();
        table.add(startGameButton).padBottom(20);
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
