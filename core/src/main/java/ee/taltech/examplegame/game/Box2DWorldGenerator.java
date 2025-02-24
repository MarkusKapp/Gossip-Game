package ee.taltech.examplegame.game;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.physics.box2d.*;

public class Box2DWorldGenerator {
    private World world;
    private TiledMap map;

    public static final float PPM = 100f; // Pixels Per Meter

    public Box2DWorldGenerator(World world, TiledMap map) {
        if (world == null) {
            throw new IllegalArgumentException("World cannot be null");
        }
        if (map == null) {
            throw new IllegalArgumentException("TiledMap cannot be null");
        }
        this.world = world;
        this.map = map;
        createWorldBorders();
    }

    private void createWorldBorders() {
        try {
            BodyDef bdef = new BodyDef();
            PolygonShape shape = new PolygonShape();
            FixtureDef fdef = new FixtureDef();
            Body body;

            for (MapObject object : map.getLayers().get("Collisions").getObjects().getByType(RectangleMapObject.class)) {
                Rectangle rectangle = ((RectangleMapObject) object).getRectangle();
                System.out.println("Processing rectangle at: (" + rectangle.x + ", " + rectangle.y + ")");

                bdef.type = BodyDef.BodyType.StaticBody;
                bdef.position.set(
                    (rectangle.getX() + rectangle.getWidth() / 2) / PPM,
                    (rectangle.getY() + rectangle.getHeight() / 2) / PPM
                );

                body = world.createBody(bdef);

                shape.setAsBox(
                    rectangle.getWidth() / 2 / PPM,
                    rectangle.getHeight() / 2 / PPM
                );
                fdef.shape = shape;
                fdef.density = 1.0f; // Set density
                fdef.friction = 0.5f; // Set friction
                fdef.restitution = 0.3f; // Set restitution
                body.createFixture(fdef);
            }

            shape.dispose();
        } catch (Exception e) {
            System.err.println("Error in createWorldBorders: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
