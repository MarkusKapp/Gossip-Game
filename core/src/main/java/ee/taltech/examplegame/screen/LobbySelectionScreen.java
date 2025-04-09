package ee.taltech.examplegame.screen;

// siin saadab sõnumi serverile

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.minlog.Log;
import ee.taltech.examplegame.game.LobbyDataManager;
import ee.taltech.examplegame.network.ServerConnection;
import ee.taltech.examplegame.network.listener.LobbyDataMessageListener;
import message.GameJoinMessage;
import message.LobbyDataMessage;
import message.LobbyJoinMessage;

import java.util.Objects;

import static ee.taltech.examplegame.component.ButtonComponents.*;

public class LobbySelectionScreen extends ScreenAdapter {
    private final Stage stage;
    private final Game game;
    private final Client client;
    private TextButton joinLobbyButton1;
    private TextButton joinLobbyButton2;
    private TextButton joinLobbyButton3;

    private final LobbyDataManager lobbyDataManager = new LobbyDataManager(this);

    public LobbySelectionScreen(Game game, Client client) {
        this.client = client;
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        this.game = game;
        ServerConnection.getInstance().getClient().sendTCP(new GameJoinMessage());

        joinLobbyButton1 = getButton(16, "Lobby 1", () -> {
            client.sendTCP(new LobbyJoinMessage(0));
            game.setScreen(new LobbyScreen(game, client));
        });

        joinLobbyButton2 = getButton(16, "Lobby 2", () -> {
            client.sendTCP(new LobbyJoinMessage(1));
            game.setScreen(new LobbyScreen(game, client));
        });

        joinLobbyButton3 = getButton(16, "Lobby 3", () -> {
            client.sendTCP(new LobbyJoinMessage(2));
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

    public void updateButtons(LobbyDataMessage lobbyDataMessage) {
        joinLobbyButton1.setText("Lobby 1 " + lobbyDataMessage.playerCount.get(0) + "/" + lobbyDataMessage.maxPlayers.get(0));
        joinLobbyButton2.setText("Lobby 2 " + lobbyDataMessage.playerCount.get(1) + "/" + lobbyDataMessage.maxPlayers.get(1));
        joinLobbyButton3.setText("Lobby 3 " + lobbyDataMessage.playerCount.get(2) + "/" + lobbyDataMessage.maxPlayers.get(2));

        if (Objects.equals(lobbyDataMessage.playerCount.get(0), lobbyDataMessage.maxPlayers.get(0))) {
            disableButton(joinLobbyButton1);
        } else {
            enableButton(joinLobbyButton1);
        }

        if (Objects.equals(lobbyDataMessage.playerCount.get(1), lobbyDataMessage.maxPlayers.get(1))) {
            disableButton(joinLobbyButton1);
        } else {
            enableButton(joinLobbyButton1);
        }

        if (Objects.equals(lobbyDataMessage.playerCount.get(2), lobbyDataMessage.maxPlayers.get(2))) {
            disableButton(joinLobbyButton1);
        } else {
            enableButton(joinLobbyButton1);
        }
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

    @Override
    public void show() {
        // Lisame listeneri, mis kuulab LobbyDataMessage sõnumeid
        client.addListener(new LobbyDataMessageListener(lobbyDataManager));
    }
}
