package ee.taltech.examplegame.screen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.esotericsoftware.kryonet.Client;



public class SettingsPopupInGame {

    private static Skin skin = new Skin(Gdx.files.internal("pixthulhu-ui.json"));
    private static Window settingsWindow; // store the popup instance
    private static Image dimOverlay;

    public static void openSettingsPopupInGame(Stage stage, Game game, Client client) {
        // Create a new window
        if (settingsWindow != null && settingsWindow.hasParent()) {
            return; // Already open
        }

        settingsWindow = new Window("", skin);
        TextArea settingsText = new TextArea("Settings", skin);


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
        closeButton.getLabel().setFontScale(0.6f); // Make text smaller
        closeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new TitleScreen(game, client));;
            }
        });
        // Close button
        TextButton backButton = new TextButton("Back", skin);
        backButton.getLabel().setFontScale(0.6f); // Make text smaller
        backButton.addListener(new ChangeListener() {
                                   @Override
                                   public void changed(ChangeEvent event, Actor actor) {
                                       if (settingsWindow != null) settingsWindow.remove();
                                       if (dimOverlay != null) dimOverlay.remove();
                                   }
                               });



        // Layout in the settings window
        settingsWindow.add(settingsText).fillX().padBottom(10).row(); // Add "Settings" at top
        settingsWindow.add(volumeLabel).padBottom(10).row(); // Add volume label below settings
        settingsWindow.add(volumeSlider).width(200).padBottom(10).row(); // Add volume slider below label
        Table buttonTable = new Table();
        buttonTable.add(closeButton).padRight(10).width(100).height(40);
        buttonTable.add(backButton).width(100).height(40);

        settingsWindow.add(buttonTable).padTop(10);

        settingsWindow.pack();
        settingsWindow.setPosition(
                (stage.getWidth() - settingsWindow.getWidth()) / 2f,
                (stage.getHeight() - settingsWindow.getHeight()) / 2f
        );
        settingsWindow.setModal(true); // block input behind
        settingsWindow.setMovable(true); // allow dragging
        settingsWindow.setResizable(false); // optional
        settingsWindow.setKeepWithinStage(true); // prevent going off-screen

        dimOverlay = new Image(new TextureRegionDrawable(new TextureRegion(new Texture(Gdx.files.internal("black-pixel.png")))));
        dimOverlay.setSize(stage.getWidth(), stage.getHeight());
        dimOverlay.getColor().a = 0.5f; // 50% opacity
        dimOverlay.setTouchable(Touchable.disabled); // let clicks pass through

        stage.addActor(dimOverlay);  // Add before window

// Optional but recommended:
        stage.setKeyboardFocus(settingsWindow);

        stage.addActor(settingsWindow);
    }
}
