package ee.taltech.examplegame.server.game.object;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.esotericsoftware.kryonet.Connection;
import ee.taltech.examplegame.server.game.GameInstance;
import ee.taltech.examplegame.server.listener.PlayerMovementListener;
import ee.taltech.examplegame.server.listener.PlayerShootingListener;
import lombok.Getter;
import lombok.Setter;
import message.dto.Direction;
import message.dto.PlayerState;

import static constant.Constants.*;

/**
 * Server-side representation of a player in the game. This class listens for player movements or shooting actions
 * and changes the player's server-side state accordingly. Lives management.
 */
@Getter
@Setter
public class Player {
    // Physics conversion scale - pixels per meter
    public static final float PPM = 100f;

    private final Connection connection;
    // Keep track of listener objects for each player connection, so they can be disposed when the game ends
    private final PlayerMovementListener movementListener = new PlayerMovementListener(this);
    private final PlayerShootingListener shootingListener = new PlayerShootingListener(this);

    private final int id;
    private final GameInstance game;
    private final World world;
    private Body body;
    private int lives = PLAYER_LIVES_COUNT;

    private boolean isGrounded = true; // True if the player can jump

    /**
     * Initializes a new server-side representation of a Player with a game reference and connection to client-side.
     *
     * @param connection Connection to client-side.
     * @param game Game instance that this player is a part of.
     * @param world Box2D world for physics simulation.
     */
    public Player(Connection connection, GameInstance game, World world) {
        this.connection = connection;
        this.id = connection.getID();
        this.game = game;
        this.world = world;
        this.connection.addListener(movementListener);
        this.connection.addListener(shootingListener);

        // Create the physics body
        createBody();
    }

    /**
     * Creates the Box2D body for the player
     */
    private void createBody() {
        // Define the body
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(300f, 0f);  // Initial position converted to meters

        // Create the body in the world
        body = world.createBody(bodyDef);

        // Define the shape
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(PLAYER_WIDTH_IN_PIXELS / (2), PLAYER_HEIGHT_IN_PIXELS / (2));

        // Define the fixture
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1.0f;
        fixtureDef.friction = 0.4f;
        fixtureDef.restitution = 0.1f;

        // Create the fixture and attach it to the body
        body.createFixture(fixtureDef).setUserData(this);

        // Dispose of the shape as it's no longer needed
        shape.dispose();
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
            case LEFT -> moveLeft();
            case RIGHT -> moveRight();
        }

        // Box2D will enforce physics constraints, but we can still clamp position if needed
        Vector2 position = body.getPosition();
        position.x = Math.max(ARENA_LOWER_BOUND_X, Math.min(position.x, (ARENA_UPPER_BOUND_X - PLAYER_WIDTH_IN_PIXELS)));
        position.y = Math.max(ARENA_LOWER_BOUND_Y, Math.min(position.y, (ARENA_UPPER_BOUND_Y - PLAYER_HEIGHT_IN_PIXELS)));
        body.setTransform(position, body.getAngle());
    }

    /**
     * Move left.
     */
    public void moveLeft() {
        float xVelocity = -PLAYER_SPEED;
        // Keep existing y velocity
        body.setLinearVelocity(xVelocity, body.getLinearVelocity().y);
    }

    /**
     * Move right.
     */
    public void moveRight() {
        float xVelocity = PLAYER_SPEED;
        // Keep existing y velocity
        body.setLinearVelocity(xVelocity, body.getLinearVelocity().y);
    }

    /**
     * Jump.
     */
    public void jump() {
        if (isGrounded) {
            // Apply an impulse at the center of the body to make it jump
            body.applyLinearImpulse(new Vector2(0, 10f), body.getWorldCenter(), true);
            isGrounded = false;
        }
    }

    /**
     * Ground contact detection - can be called by a contact listener when player touches ground
     */
    public void setGrounded(boolean grounded) {
        this.isGrounded = grounded;
    }

    /**
     * Returns the current state of the player, consisting of their position and remaining lives.
     */
    public PlayerState getState() {
        PlayerState playerState = new PlayerState();
        playerState.setId(connection.getID());
        // Convert back to pixel coordinates for rendering
        playerState.setX(body.getPosition().x);
        playerState.setY(body.getPosition().y);
        playerState.setLives(lives);
        return playerState;
    }

    public void shoot(Direction direction) {
        // Adjust bullet spawn position to be in the center of player
        float centerX = body.getPosition().x + PLAYER_WIDTH_IN_PIXELS / 2;
        float centerY = body.getPosition().y + PLAYER_HEIGHT_IN_PIXELS / 2;
        game.addBullet(
            new Bullet(centerX, centerY, direction, id)
        );
    }

    public void decreaseLives() {
        if (lives > 0) {
            setLives(getLives() - 1);
        }
    }

    /**
     * Removes the movement and shooting listeners from the player's connection and disposes of Box2D body.
     * This should be called when the player disconnects or the game ends.
     */
    public void dispose() {
        connection.removeListener(movementListener);
        connection.removeListener(shootingListener);
        // Clean up Box2D resources
        if (world != null && body != null) {
            world.destroyBody(body);
            body = null;
        }
    }
}
