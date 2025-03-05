package ee.taltech.examplegame.game;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import ee.taltech.examplegame.util.Sprites;
import message.dto.Direction;

import static constant.Constants.PLAYER_HEIGHT_IN_PIXELS;
import static constant.Constants.PLAYER_WIDTH_IN_PIXELS;

public class Player {
    private final int id;
    private float x;
    private float y;
    private Direction direction = Direction.RIGHT;
    TextureRegion[][] tmp;
    TextureRegion[] frames;
    float stateTime;
    Animation<TextureRegion> animation;

    private static final int FRAME_COLS = 8;
    private static final int FRAME_ROWS = 8;
    private static final float FRAME_DURATION = 0.5f;

    private Animation<TextureRegion> walkRightAnimation;
    private Animation<TextureRegion> walkLeftAnimation;

    public Player(int id) {
        this.id = id;

        TextureRegion[][] tmp = TextureRegion.split(Sprites.testingPlayer,
            16 / FRAME_COLS,
            16 / FRAME_ROWS);

        // Extract right-walking frames (row 0)
        TextureRegion[] rightFrames = new TextureRegion[FRAME_COLS];
        for (int i = 0; i < 4; i++) {
            rightFrames[i] = new TextureRegion(tmp[6][i], 16, 16, 16, 16);
        }
        walkRightAnimation = new Animation<>(FRAME_DURATION, rightFrames);

        // Extract left-walking frames (row 1)
        TextureRegion[] leftFrames = new TextureRegion[FRAME_COLS];
        for (int i = 0; i < 4; i++) {
            leftFrames[i] = new TextureRegion(tmp[2][i], 16, 16, 16, 16);
        }
        walkLeftAnimation = new Animation<>(FRAME_DURATION, leftFrames);
    }


    public int getId() {
        return id;
    }

    public void setX(float x) {
        if (x > this.x) {
            direction = Direction.RIGHT;
        } else if (x < this.x) {
            direction = Direction.LEFT;
        }
        this.x = x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public void render(SpriteBatch spriteBatch) {
        if (Sprites.testingPlayer == null) {
            System.out.println("Texture not loaded correctly!");
            return;
        }

        try {
            // Splitting the sprite sheet into 6 columns and 8 rows
            TextureRegion[][] tmp = TextureRegion.split(Sprites.testingPlayer,
                Sprites.testingPlayer.getWidth() / 6,
                Sprites.testingPlayer.getHeight() / 8);

            // Use the appropriate row based on the direction
            TextureRegion currentFrame;

            if (direction == Direction.RIGHT) {
                // Right movement frames are in row 5 (index 5)
                int frameIndex = (int) (stateTime / FRAME_DURATION) % 6; // Loop through the 6 frames
                currentFrame = tmp[5][frameIndex]; // Row 6, columns 0-5 for right animation
            } else {
                // Left movement frames are in row 1 (index 1)
                int frameIndex = (int) (stateTime / FRAME_DURATION) % 6; // Loop through the 6 frames
                currentFrame = tmp[1][frameIndex]; // Row 2, columns 0-5 for left animation
            }

            // Draw the current frame
            spriteBatch.draw(currentFrame, x, y, PLAYER_WIDTH_IN_PIXELS, PLAYER_HEIGHT_IN_PIXELS);

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error while rendering animation!");
        }
    }
}
