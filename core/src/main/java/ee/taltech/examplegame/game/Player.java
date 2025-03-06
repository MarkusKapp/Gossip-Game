package ee.taltech.examplegame.game;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.physics.box2d.*;
import ee.taltech.examplegame.screen.Demo;
import ee.taltech.examplegame.util.Sprites;



import static constant.Constants.PLAYER_HEIGHT_IN_PIXELS;
import static constant.Constants.PLAYER_WIDTH_IN_PIXELS;

public class Player {
    private final int id;
    private float x;
    private float y;
    private World world;
    private Body b2body;

    public Player(int id) {
        this.id = id;
    }
    public Player(World world) {
        this(0);
        this.world = world;
        definePlayer();
    }
    private void definePlayer() {
        BodyDef bdef = new BodyDef();
        bdef.position.set(32 / Demo.PPM, 32 / Demo.PPM);
        bdef.type = BodyDef.BodyType.DynamicBody;
        b2body = world.createBody(bdef);
        FixtureDef fdef = new FixtureDef();
        CircleShape shape = new CircleShape();
        shape.setRadius(10 / Demo.PPM);

        fdef.shape = shape;
        b2body.createFixture(fdef);
    }

    public int getId() {
        return id;
    }

    public void setX(float x) {
        this.x = x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public void render(SpriteBatch spriteBatch) {
        // draw the player sprite
        spriteBatch.draw(Sprites.playerTexture, x, y, PLAYER_WIDTH_IN_PIXELS, PLAYER_HEIGHT_IN_PIXELS);
    }
}
