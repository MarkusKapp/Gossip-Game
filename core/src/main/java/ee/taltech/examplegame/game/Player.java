package ee.taltech.examplegame.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import ee.taltech.examplegame.util.Sprites;
import message.dto.Direction;


import static constant.Constants.PLAYER_HEIGHT_IN_PIXELS;
import static constant.Constants.PLAYER_WIDTH_IN_PIXELS;
import static ee.taltech.examplegame.game.Box2DWorldGenerator.PPM;

public class Player {
    private int id;
    private World world;
    private float x;
    private float y;
    private Direction direction = Direction.RIGHT;
    TextureRegion[][] tmp;
    TextureRegion[] frames;
    float stateTime;
    Animation<TextureRegion> animation;
    float prevX;
    float prevY;
    public Body b2body;


    private static final int FRAME_COLS = 8;
    private static final int FRAME_ROWS = 8;
    private static final float FRAME_DURATION = 0.05f;

    private Animation<TextureRegion> walkRightAnimation;
    private Animation<TextureRegion> walkLeftAnimation;

    public Player(World world) {
        this.world = world;
        definePlayer();
    }
    public Player(int id) {
        this.id = id;
    }

    public void definePlayer() {
        BodyDef bdef = new BodyDef();
        bdef.position.set(32, 32);
        bdef.type = BodyDef.BodyType.DynamicBody;
        b2body = world.createBody(bdef);

        FixtureDef fdef = new FixtureDef();
        // Use a box shape to match the server's collision shape
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(PLAYER_WIDTH_IN_PIXELS / (2), PLAYER_HEIGHT_IN_PIXELS / (2));

        fdef.shape = shape;
        Fixture fixture = b2body.createFixture(fdef);
        fixture.setUserData(this); // Set user data to this Player instance

        shape.dispose(); // Dispose of the shape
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
    private boolean isGrounded = false;

    public void setGrounded(boolean grounded) {
        this.isGrounded = grounded;
    }

    public boolean isGrounded() {
        return isGrounded;
    }

    public void render(SpriteBatch spriteBatch) {
        // Splitting the sprite sheet into columns and rows
        TextureRegion[][] tmp = TextureRegion.split(Sprites.testingPlayer,
            Sprites.testingPlayer.getWidth() / 8,
            Sprites.testingPlayer.getHeight() / 8);

        boolean isMoving = (x != prevX);

        // Update stateTime only if the player is moving
        if (isMoving) {
            stateTime += Gdx.graphics.getDeltaTime();
        }

        // Update previous position
        prevX = x;
        prevY = y;

        // Extract right-walking frames (row 6)
        TextureRegion[] rightFrames = new TextureRegion[4];
        for (int i = 0; i < 4; i++) {
            rightFrames[i] = tmp[6][i];
        }
        walkRightAnimation = new Animation<>(FRAME_DURATION, rightFrames);

        // Extract left-walking frames (row 2)
        TextureRegion[] leftFrames = new TextureRegion[4];
        for (int i = 0; i < 4; i++) {
            leftFrames[i] = tmp[2][i];
        }
        walkLeftAnimation = new Animation<>(FRAME_DURATION, leftFrames);

        // Use the appropriate animation based on the direction
        TextureRegion currentFrame;

        if (direction == Direction.RIGHT) {
            currentFrame = walkRightAnimation.getKeyFrame(stateTime, true);
        } else {
            currentFrame = walkLeftAnimation.getKeyFrame(stateTime, true);
        }

        // Draw the current frame
        spriteBatch.draw(currentFrame, x, y, PLAYER_WIDTH_IN_PIXELS, PLAYER_HEIGHT_IN_PIXELS);

        }
    }


