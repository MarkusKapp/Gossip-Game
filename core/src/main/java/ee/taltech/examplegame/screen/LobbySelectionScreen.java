package ee.taltech.examplegame.screen;

// siin saadab sõnumi serverile

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.minlog.Log;

import static ee.taltech.examplegame.component.ButtonComponents.getButton;

public class LobbySelectionScreen extends ScreenAdapter {
    private final Stage stage;
    private final Game game;
    private final Client client;

    public LobbySelectionScreen(Game game, Client client) {
        this.client = client;
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        // lobby buttons
        this.game = game;

        var joinLobbyButton1 = getButton(16, "Lobby 1", () -> {
            client.sendUDP("Send lobby info please");
            client.addListener(new Listener.ThreadedListener(new Listener() {
                @Override
                public void received(Connection connection, Object object) {
                    if (object instanceof String && object.equals("mine perse")) {
                        Log.info("mine perse");
                    } else if (object instanceof String && object.equals("Mine siis")){
                        Log.info("Mine siis");
                    }
                }
            }));
            game.setScreen(new LobbyScreen(game, client));
        });

        var joinLobbyButton2 = getButton(16, "Lobby 2", () -> {
            game.setScreen(new LobbyScreen(game, client));
        });

        var joinLobbyButton3 = getButton(16, "Lobby 3", () -> {
            game.setScreen(new LobbyScreen(game, client));
        });

        var goBackButton = getButton(16, "Back", () -> {
            game.setScreen(new TitleScreen(game, client));
        });

        var table = new Table();
        table.setFillParent(true);
        table.add(joinLobbyButton1).padBottom(20);
        table.row();
        table.add(joinLobbyButton2).padBottom(20);
        table.row();
        table.add(joinLobbyButton3).padBottom(20);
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
