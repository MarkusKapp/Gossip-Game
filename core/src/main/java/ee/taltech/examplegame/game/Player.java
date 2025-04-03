package ee.taltech.examplegame.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import ee.taltech.examplegame.util.CollisionCategories;
import ee.taltech.examplegame.util.Sprites;
import message.dto.Direction;
import message.dto.PlayerState;

import static constant.Constants.PLAYER_HEIGHT_IN_PIXELS;
import static constant.Constants.PLAYER_WIDTH_IN_PIXELS;
import static ee.taltech.examplegame.game.Box2DWorldGenerator.PPM;

public class Player extends Sprites {
    private final int id;
    private final World world;
    private float x;
    private float y;
    private Direction direction = Direction.RIGHT;
    TextureRegion[][] tmp;
    TextureRegion[] frames;
    float stateTime;
    Animation<TextureRegion> animation;
    float prevX;
    float prevY;

    private static final int FRAME_COLS = 8;
    private static final int FRAME_ROWS = 8;
    private static final float FRAME_DURATION = 0.05f;

    private Animation<TextureRegion> walkRightAnimation;
    private Animation<TextureRegion> walkLeftAnimation;
    private boolean grounded;
    private Body body;

    public Player(World world, int id) {
        this.world = world;
        this.id = id;
        this.x = 300;
        this.y = 0;
        createBody(world);
    }

    public void createBody(World world) {
        // Define body definition
        // Create the body in the world
        if (body == null) {
            BodyDef bdef = new BodyDef();
            bdef.position.set(x, y); // or whatever initial pos
            bdef.type = BodyDef.BodyType.DynamicBody;
            body = world.createBody(bdef);

            // Define shape and fixture
            PolygonShape shape = new PolygonShape();
            shape.setAsBox(8, 12); // half-width, half-height


            FixtureDef fdef = new FixtureDef();
            // Add collision filtering
            fdef.filter.categoryBits = CollisionCategories.PLAYER_BIT; // I am a player
            fdef.filter.maskBits = CollisionCategories.GROUND_BIT | CollisionCategories.OBJECT_BIT; // I collide with ground and objects
            fdef.shape = shape;
            fdef.density = 1f;
            fdef.friction = 0.5f;
            body.createFixture(fdef);
            shape.dispose();
        } else {
            this.body.setTransform(x + PLAYER_WIDTH_IN_PIXELS / 2, y + PLAYER_HEIGHT_IN_PIXELS / 2, 0);
        }
    }

    public Body getBody() {
        return body;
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
        stateTime++;
    }

    public float getX() {
        return x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public float getY() {
        return y;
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
        spriteBatch.draw(currentFrame,
            body.getPosition().x - PLAYER_WIDTH_IN_PIXELS / 2,
            body.getPosition().y - PLAYER_HEIGHT_IN_PIXELS,
            PLAYER_WIDTH_IN_PIXELS,
            PLAYER_HEIGHT_IN_PIXELS);

    }

    public void updateFromServer(PlayerState state) {
        this.x = state.getX();
        this.y = state.getY();
        this.body.applyForceToCenter(
            (this.x - prevX) * 100000000f,
            (this.y - prevY) * 100000000f, true
        );
        this.body.setLinearVelocity(Vector2.Zero);
        this.body.setAngularVelocity(0);
//        body.setTransform(state.getX(), state.getY(), 0); // Convert to meters
    }

    public void setGrounded(boolean b) {
        this.grounded = b;
    }
}
