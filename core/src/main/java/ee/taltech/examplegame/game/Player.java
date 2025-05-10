package ee.taltech.examplegame.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.World;

import ee.taltech.examplegame.util.Sprites;
import message.dto.Direction;
import message.dto.PlayerState;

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
    float prevX;
    float prevY;
    private Boolean isLocalPlayer;
    private int playerNumber;

    private static final int FRAME_COLS = 8;
    private static final int FRAME_ROWS = 8;
    private static final float FRAME_DURATION = 0.05f;

    private Animation<TextureRegion> walkRightAnimation;
    private Animation<TextureRegion> walkLeftAnimation;
    private boolean grounded;
    private Body body;

    public Player(World world, int id, int playerNumber) {
        //this.world = world;
        this.id = id;
        this.x = 300;
        this.y = 50f;
        this.playerNumber = playerNumber;
    }

    public int getPlayerNumber() {
        return playerNumber;
    }

    public Body getBody() {
        return body;
    }

    public void setPlayerNumber(int num) {
        this.playerNumber = num;
    }

    public int getId() {
        return id;
    }

    public float getY() {
        return y;
    }

    public float getX() {
        return x;
    }

    public void setX(float x) {
        if (x > this.x) {
            direction = Direction.RIGHT;
        } else if (x < this.x) {
            direction = Direction.LEFT;
        }
        this.x = x;
        stateTime++;
    }

    public void setY(float y) {
        this.y = y;
    }

    public void setLocalPlayer(boolean localPlayer) {
        isLocalPlayer = localPlayer;
    }

    public void render(SpriteBatch spriteBatch) {
        Texture texture;
        if (playerNumber == 1) {
            texture = Sprites.charGirl;
        } else {
            texture = Sprites.charBoy;
        }

        spriteBatch.draw(
            texture,
            x - PLAYER_WIDTH_IN_PIXELS / 2f + 32,
            y - PLAYER_HEIGHT_IN_PIXELS / 2f + 16,
            PLAYER_WIDTH_IN_PIXELS,
            PLAYER_HEIGHT_IN_PIXELS
        );
    }

    public void updateFromServer(PlayerState state) {
        this.x = state.getX();
        this.y = state.getY();
    }

    public void setGrounded(boolean b) {
        this.grounded = b;
    }
}

