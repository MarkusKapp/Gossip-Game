package ee.taltech.examplegame.screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.esotericsoftware.kryonet.Client;



public class SettingsPopupInGame {

    private static Skin skin = new Skin(Gdx.files.internal("glassy-ui.json"));

    public static void openSettingsPopupInGame(Stage stage, Game game, Client client) {
        // Create a new window
        Window settingsWindow = new Window("Settings", skin);

        // Create a slider to control volume
        final Slider volumeSlider = new Slider(0f, 1f, 0.01f, false, skin);
        volumeSlider.setValue(MusicControl.getInstance().getMusicVolume());

        final Label volumeLabel = new Label("Volume: " + (int)(volumeSlider.getValue() * 100) + "%", skin);

        // Volume slider listener
        volumeSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float newVolume = volumeSlider.getValue();
                MusicControl.getInstance().setMusicVolume(newVolume);
                volumeLabel.setText("Volume: " + (int)(newVolume * 100) + "%");
            }
        });

        // Close button
        TextButton closeButton = new TextButton("Exit", skin);
        closeButton.getLabel().setFontScale(0.8f); // Make text smaller
        closeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new TitleScreen(game, client));;
            }
        });
        // Close button
        TextButton backButton = new TextButton("Back", skin);
        backButton.getLabel().setFontScale(0.8f); // Make text smaller
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                settingsWindow.remove();
            }
        });



        // Layout in the settings window
        settingsWindow.add(volumeLabel).padBottom(10).row();
        settingsWindow.add(volumeSlider).width(200).padBottom(10).row();
        settingsWindow.add(closeButton).padTop(10);
        settingsWindow.add(backButton).padTop(10);

        settingsWindow.pack();
        settingsWindow.setPosition(
                (stage.getWidth() - settingsWindow.getWidth()) / 2f,
                (stage.getHeight() - settingsWindow.getHeight()) / 2f
        );

        stage.addActor(settingsWindow);
    }
}
