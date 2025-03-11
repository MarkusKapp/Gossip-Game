package ee.taltech.examplegame.game;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.EllipseMapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Ellipse;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.physics.box2d.*;

public class Box2DWorldGenerator {
    private World world;
    private TiledMap map;
    private PolygonShape character;

    public static final float PPM = 120f; // Pixels Per Meter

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

//            for (MapObject object : map.getLayers().get("Collisions").getObjects().getByType(RectangleMapObject.class)) {
//                Rectangle rectangle = ((RectangleMapObject) object).getRectangle();
//                System.out.println("Processing rectangle at: (" + rectangle.x + ", " + rectangle.y + ")");
//
//                bdef.type = BodyDef.BodyType.StaticBody;
//                bdef.position.set(
//                    (rectangle.getX() + rectangle.getWidth() / 2),
//                    (rectangle.getY() + rectangle.getHeight() / 2)
//                );
//
//                body = world.createBody(bdef);
//
//                shape.setAsBox(
//                    rectangle.getWidth() / 2 * PPM,
//                    rectangle.getHeight() / 2 * PPM
//                );
//                fdef.shape = shape;
//                fdef.density = 1.0f; // Set density
//                fdef.friction = 0.5f; // Set friction
//                fdef.restitution = 0.3f; // Set restitution
//                body.createFixture(fdef);
//            }
//            for (MapObject object : map.getLayers().get("Collisions").getObjects().getByType(EllipseMapObject.class)) {
//                Ellipse ellipse = ((EllipseMapObject) object).getEllipse();
//                System.out.println("Processing ellipse at: (" + ellipse.x + ", " + ellipse.y + ")");
//
//            }
            for (MapObject object : map.getLayers().get("Collisions").getObjects().getByType(TiledMapTileMapObject.class)) {
                TiledMapTileMapObject tileObject = (TiledMapTileMapObject) object;

                float x = tileObject.getX();
                float y = tileObject.getY();

                float width = tileObject.getProperties().get("width", Float.class);
                float height = tileObject.getProperties().get("height", Float.class);

                System.out.println("Processing tile at: (" + x + ", " + y + ")");

                bdef.type = BodyDef.BodyType.StaticBody;
                bdef.position.set(x + width / 2, y + height / 2);
                body = world.createBody(bdef);

                shape.setAsBox(width / 2, height / 2);
                fdef.shape = shape;
                body.createFixture(fdef);
            }
            for (MapObject object : map.getLayers().get("Collisions").getObjects().getByType(PolygonMapObject.class)) {
                PolygonMapObject polygonObject = (PolygonMapObject) object;

                float[] vertices = polygonObject.getPolygon().getTransformedVertices();
                float x = polygonObject.getPolygon().getX();
                float y = polygonObject.getPolygon().getY();

                float width = polygonObject.getProperties().get("width", Float.class);
                float height = polygonObject.getProperties().get("height", Float.class);

                System.out.println("Processing tile at: (" + x + ", " + y + ")");

                bdef.type = BodyDef.BodyType.StaticBody;
                bdef.position.set(x + width / 2, y + height / 2);
                body = world.createBody(bdef);

                shape.setAsBox(width / 2, height / 2);
                fdef.shape = shape;
                body.createFixture(fdef);
            }

            shape.dispose();
        } catch (Exception e) {
            System.err.println("Error in createWorldBorders: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
