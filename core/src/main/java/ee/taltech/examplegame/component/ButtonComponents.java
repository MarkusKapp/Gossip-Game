package ee.taltech.examplegame.component;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

import static com.badlogic.gdx.graphics.Color.*;
import static ee.taltech.examplegame.util.Font.getPixelFont;


/**
 * Utility class for creating different types of buttons.
 * Provides methods to generate standard TextButtons.
 */
public class ButtonComponents {


    /**
     * This allows passing custom click behavior (function) into the getButton method as a lambda or method reference.
     * In short, for handling clicks.
     */
    public interface OnClickHandler {
        void handleClick();  // Defines the action (function) to be triggered when the button is clicked.
    }

    /**
     * Creates a text button with a specified font size and text.
     *
     * @param fontSize       Font size of the button text.
     * @param text           Text displayed on the button.
     * @param onClickHandler The action (function) to perform when the button is clicked.
     */
    public static TextButton getButton(int fontSize, String text, OnClickHandler onClickHandler) {
        // styling the button
        TextButtonStyle style = createButtonStyle(fontSize);
        TextButton button = createButtonWithPadding(text, style);

        // for handling clicks - a specific function is triggered with each click
        ClickListener clickListener = new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onClickHandler.handleClick();
                super.clicked(event, x, y);
            }
        };
        button.addListener(clickListener);
        return button;
    }

    private static TextButtonStyle createButtonStyle(int fontSize) {
        TextButtonStyle style = new TextButton.TextButtonStyle();

        // Load TTF font and convert it to BitmapFont
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/dogica.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = fontSize;
        parameter.color = WHITE;

        // Generate BitmapFont from TTF
        style.font = generator.generateFont(parameter);
        generator.dispose(); // Vabasta mälu pärast fonti loomist

        // Add button textures
        style.up = new TextureRegionDrawable(new TextureRegion(new Texture("button/up.png")));
        style.over = new TextureRegionDrawable(new TextureRegion(new Texture("button/down2.png")));

        return style;
    }

    public static void disableButton(TextButton button) {
        button.setTouchable(Touchable.disabled);
        button.getStyle().fontColor = Color.GRAY;
        button.getStyle().overFontColor = Color.GRAY;
    }

    public static void enableButton(TextButton button) {
        button.setTouchable(Touchable.enabled);
        button.getStyle().fontColor = Color.WHITE;
        button.getStyle().overFontColor = Color.WHITE;
    }

    private static TextButton createButtonWithPadding(String text, TextButtonStyle style) {
        TextButton button = new TextButton(text, style);
        button.pad(8);
        button.padLeft(14);
        button.padRight(14);
        return button;
    }

}
