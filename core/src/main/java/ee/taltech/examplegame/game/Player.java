package ee.taltech.examplegame.game;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import ee.taltech.examplegame.util.Sprites;
import message.PlayerMovementMessage;
import message.dto.Direction;

import static constant.Constants.PLAYER_HEIGHT_IN_PIXELS;
import static constant.Constants.PLAYER_WIDTH_IN_PIXELS;

public class Player {
    private final int id;
    private float x;
    private float y;
    private Direction direction;

    public Player(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setX(float x) {
        if (x > this.x) {
            direction = Direction.RIGHT;
        } else {
            direction = Direction.LEFT;
        }
        this.x = x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public void render(SpriteBatch spriteBatch) {
        // draw the player sprite
        TextureRegion topLeft = new TextureRegion(Sprites.testingPlayer, 0, 0, 32, 32);
        TextureRegion topRight = new TextureRegion(Sprites.testingPlayer, 96, 0, 32, 32);
        if (direction == Direction.RIGHT) {
            spriteBatch.draw(topLeft, x, y, PLAYER_WIDTH_IN_PIXELS, PLAYER_HEIGHT_IN_PIXELS);
        } else if (direction == Direction.LEFT) {
            spriteBatch.draw(topRight, x, y, PLAYER_WIDTH_IN_PIXELS, PLAYER_HEIGHT_IN_PIXELS);
        }

    }
}
