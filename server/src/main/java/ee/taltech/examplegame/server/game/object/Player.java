package ee.taltech.examplegame.server.game.object;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Fixture;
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
import static constant.Constants.PLAYER_WIDTH_IN_PIXELS;

/**
 * Server-side representation of a player in the game. This class listens for player movements or shooting actions
 * and changes the player's server-side state accordingly. Lives management.
 */
@Getter
@Setter
public class Player {
    private static final float PPM = 100f;
    private final Connection connection;
    // Keep track of listener objects for each player connection, so they can be disposed when the game ends
    private final PlayerMovementListener movementListener = new PlayerMovementListener(this);
    private final PlayerShootingListener shootingListener = new PlayerShootingListener(this);

    private final int id;
    private final GameInstance game;
    private float x = 570f;
    private float y = 850f;
    private int lives = PLAYER_LIVES_COUNT;
    private float velocityY = 0f;
    private Body body;
    private World world;

    private int playerNumber;

    private boolean isGrounded = true; // True if the player can jump

    /**
     * Initializes a new server-side representation of a Player with a game reference and connection to client-side.
     *
     * @param connection Connection to client-side.
     * @param game Game instance that this player is a part of.
     */
    public Player(Connection connection, GameInstance game, Integer playerNumber, World world) {
        this.connection = connection;
        this.playerNumber = playerNumber;
        this.id = connection.getID();
        this.game = game;
        this.connection.addListener(movementListener);
        this.connection.addListener(shootingListener);
        this.world = world;
        createBody(world);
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
            shape.setAsBox(
                (PLAYER_WIDTH_IN_PIXELS) / PPM,
                (PLAYER_HEIGHT_IN_PIXELS) / PPM
            );

            FixtureDef fdef = new FixtureDef();
            // Add collision filtering
            fdef.shape = shape;
            fdef.density = 1.0f;  // Adjust for desired mass
            fdef.friction = 0.0f; // Friction against other dynamic/static bodies (adjust!)
            fdef.restitution = 0f;
            body.setLinearDamping(0f);
            Fixture fixture = body.createFixture(fdef);
            fixture.setUserData("player");


            body.createFixture(fdef);

            shape.dispose();
        }
    }

    public void updatePlayer() {
        if (body != null) {
            x = body.getPosition().x - PLAYER_WIDTH_IN_PIXELS / 2f - 8;
            y = body.getPosition().y - PLAYER_HEIGHT_IN_PIXELS / 2f;
            float verticalVelocity = body.getLinearVelocity().y;
            isGrounded = (verticalVelocity > -0.2f && verticalVelocity < 0.2f);

            // Debugging: Print velocity and isGrounded
            System.out.println("Velocity Y: " + verticalVelocity + ", Grounded: " + isGrounded);

            enforceArenaBounds();
        }
    }




    /**
     * Moves the player in the specified direction within the arena bounds.
     *
     * @param direction The direction in which the player moves.
     */
    public void move(Direction direction) {
        if (direction == null) return;

//        switch (direction) {
//            case UP:
//                jump();
//                break;
//            case LEFT:
//                body.applyLinearImpulse(new Vector2(-10f, 0), body.getWorldCenter(), true);
//                break;
//            case RIGHT:
//                body.applyLinearImpulse(new Vector2(10f, 0), body.getWorldCenter(), true);
//                break;
//        }
        if (direction == Direction.UP) {
            body.applyLinearImpulse(new Vector2(0, 50f), body.getWorldCenter(), true);
        }

        else if (direction == Direction.RIGHT && body.getLinearVelocity().x <= 50) {
            body.setLinearVelocity(new Vector2(50f, 0));
        }
        else if (direction == Direction.LEFT && body.getLinearVelocity().x >= -50) {
            body.setLinearVelocity(new Vector2(-50f, 0));
        }
        else {
            body.applyLinearImpulse(new Vector2(0, 0), body.getWorldCenter(), true);
        }
    }

    /**
     * Jump.
     */
    public void jump() {
        body.applyLinearImpulse(new Vector2(0, 5f), body.getPosition(), true);
//        if (isGrounded) {
//            // Apply jump impulse
//
//            // Set isGrounded to false as the player is now in the air
//            isGrounded = false;
//        }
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
        playerState.setPlayerNumber(playerNumber);
        playerState.setX(x);
        playerState.setY(y);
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
