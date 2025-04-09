package ee.taltech.examplegame.server.game.object;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.Shape;
import com.badlogic.gdx.physics.box2d.World;
import com.esotericsoftware.kryonet.Connection;
import ee.taltech.examplegame.server.game.GameInstance;
import ee.taltech.examplegame.server.listener.PlayerMovementListener;
import ee.taltech.examplegame.server.listener.PlayerShootingListener;
import lombok.Getter;
import lombok.Setter;
import message.dto.Direction;
import message.dto.PlayerState;

import static constant.Constants.ARENA_LOWER_BOUND_X;
import static constant.Constants.ARENA_LOWER_BOUND_Y;
import static constant.Constants.ARENA_UPPER_BOUND_X;
import static constant.Constants.ARENA_UPPER_BOUND_Y;
import static constant.Constants.PLAYER_HEIGHT_IN_PIXELS;
import static constant.Constants.PLAYER_LIVES_COUNT;
import static constant.Constants.PLAYER_SPEED;
import static constant.Constants.PLAYER_WIDTH_IN_PIXELS;

/**
 * Server-side representation of a player in the game. This class listens for player movements or shooting actions
 * and changes the player's server-side state accordingly. Lives management.
 */
@Getter
@Setter
public class Player {
    private static final float PPM = 100;
    private final Connection connection;
    // Keep track of listener objects for each player connection, so they can be disposed when the game ends
    private final PlayerMovementListener movementListener = new PlayerMovementListener(this);
    private final PlayerShootingListener shootingListener = new PlayerShootingListener(this);

    private final int id;
    private final GameInstance game;
    private float x = 300f;
    private float y = 200f;
    private int lives = PLAYER_LIVES_COUNT;
    private float velocityY = 0f;
    private static final float gravity = 0.5f;
    private static final float jumpStrength = 10f;
    private Body body;


    private boolean isGrounded = true; // True if the player can jump

    /**
     * Initializes a new server-side representation of a Player with a game reference and connection to client-side.
     *
     * @param connection Connection to client-side.
     * @param game Game instance that this player is a part of.
     */
    public Player(Connection connection, GameInstance game) {
        this.connection = connection;
        this.id = connection.getID();
        this.game = game;
        this.connection.addListener(movementListener);
        this.connection.addListener(shootingListener);
    }

    public void createBody(World world) {
        // Define body definition
        // Create the body in the world
        if (body == null) {
            BodyDef bdef = new BodyDef();
            bdef.position.set(x, y);
            bdef.type = BodyDef.BodyType.DynamicBody;
            body = world.createBody(bdef);

            // Define shape and fixture
            PolygonShape shape = new PolygonShape();
            shape.setAsBox(8, 10);

            FixtureDef fdef = new FixtureDef();
            // Add collision filtering
            fdef.shape = (Shape) shape;
            fdef.density = 1f;
            fdef.friction = 1f;
            body.setLinearDamping(1f);
            body.createFixture(fdef);

            shape.dispose();
        } else {
            this.body.setTransform((x + PLAYER_WIDTH_IN_PIXELS / 2) / PPM, (y + PLAYER_HEIGHT_IN_PIXELS / 2) / PPM, 0);
        }
    }



    /**
     * Moves the player in the specified direction within the arena bounds.
     *
     * @param direction The direction in which the player moves.
     */
    public void move(Direction direction) {
        if (direction == null) return;

        switch (direction) {
            case UP -> jump();
            case LEFT -> body.applyForceToCenter(new Vector2(-50000f, 0), true);
            case RIGHT -> body.applyForceToCenter(new Vector2(50000f, 0), true);
        }

        //applyGravitation();
        enforceArenaBounds();
    }


    /**
     * Move left.
     */
    public void moveLeft() {
        float movementFactor = isGrounded ? 1f : 0.6f; // Reduce control in air
        x -= PLAYER_SPEED * movementFactor;
    }

    /**
     * Move right.
     */
    public void moveRight() {
        float movementFactor = isGrounded ? 1f : 0.6f; // Reduce control in air
        x += PLAYER_SPEED * movementFactor;
    }


    /**
     * Jump.
     */
    public void jump() {
        body.applyLinearImpulse(new Vector2(0, 18000f), body.getPosition(), true);
    }

    /**
     * Gravitation on player.
     */
    public void applyGravitation() {
        velocityY -= gravity; // Apply gravity continuously
        y += velocityY;

        if (y <= 0) { // Ground collision detection
            y = 0;
            velocityY = 0;
            isGrounded = true;
        }
    }

    /**
     * Ensures the player stays within the arena bounds.
     */
    private void enforceArenaBounds() {
        body.getPosition().x = Math.max(ARENA_LOWER_BOUND_X, Math.min(body.getPosition().x, ARENA_UPPER_BOUND_X - PLAYER_WIDTH_IN_PIXELS));
        body.getPosition().y = Math.max(ARENA_LOWER_BOUND_Y, Math.min(body.getPosition().y, ARENA_UPPER_BOUND_Y - PLAYER_HEIGHT_IN_PIXELS));
    }

    /**
     * Returns the current state of the player, consisting of their position and remaining lives.
     */
    public PlayerState getState() {
        PlayerState playerState = new PlayerState();
        playerState.setId(id);
        playerState.setX(body.getPosition().x);
        playerState.setY(body.getPosition().y);
        playerState.setLives(lives);
        return playerState;
    }

    public void shoot(Direction direction) {
        // adjust bullet spawn position to be in the center of player
        game.addBullet(
            new Bullet(x + PLAYER_WIDTH_IN_PIXELS / 2, y + PLAYER_HEIGHT_IN_PIXELS / 2, direction, id)
        );
    }


    public void decreaseLives() {
        if (lives > 0) {
            setLives(getLives() - 1);
        }
    }


    /**
     * Removes the movement and shooting listeners from the player's connection.
     * This should be called when the player disconnects or the game ends.
     * Disposing of the listeners prevents potential thread exceptions when reusing
     * same connections for future game instances.
     */
    public void dispose() {
        connection.removeListener(movementListener);
        connection.removeListener(shootingListener);
    }

}
