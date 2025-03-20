package ee.taltech.examplegame.game;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.EllipseMapObject;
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

    public static final float PPM = 100f; // Make sure this matches your Player class PPM

    public Box2DWorldGenerator(World world, TiledMap map) {
        this.world = world;
        this.map = map;
        createCollisionBodies();
    }

    private void createCollisionBodies() {
        BodyDef bdef = new BodyDef();
        PolygonShape shape = new PolygonShape();
        FixtureDef fdef = new FixtureDef();
        Body body;

        // Process TiledMapTileMapObject objects (your tiles)
        for (MapObject object : map.getLayers().get("Collisions").getObjects().getByType(TiledMapTileMapObject.class)) {
            TiledMapTileMapObject tileObject = (TiledMapTileMapObject) object;

            float x = tileObject.getX();  // Convert to meters
            float y = tileObject.getY();  // Convert to meters

            // Get the width and height, or default to tile width/height
            float width;
            float height;

            // Try to get width/height from properties
            if (tileObject.getProperties().containsKey("width") && tileObject.getProperties().containsKey("height")) {
                width = tileObject.getProperties().get("width", Float.class);
                height = tileObject.getProperties().get("height", Float.class);
            }
            // Otherwise use the tile's default size
            else if (tileObject.getTile() != null) {
                width = tileObject.getTile().getTextureRegion().getRegionWidth();
                height = tileObject.getTile().getTextureRegion().getRegionHeight();
            } else {
                // Skip if we can't determine size
                continue;
            }

            bdef.type = BodyDef.BodyType.StaticBody;
            bdef.position.set(x + width / 2, y + height / 2);  // Center of the tile
            body = world.createBody(bdef);

            shape.setAsBox(width / 2, height / 2);  // Half-width and half-height for Box2D
            fdef.shape = shape;
            fdef.friction = 0.5f;
            fdef.restitution = 0.1f;

            // Create a fixture and tag it as "ground" for collision detection
            body.createFixture(fdef).setUserData("ground");
        }

        // Add code for RectangleMapObject and other types if needed

        shape.dispose();

    }
}
