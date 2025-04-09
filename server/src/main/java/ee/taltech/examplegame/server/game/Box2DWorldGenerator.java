//package ee.taltech.examplegame.server.game;
//
//import com.badlogic.gdx.maps.MapObject;
//import com.badlogic.gdx.maps.tiled.TiledMap;
//import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
//import com.badlogic.gdx.physics.box2d.*;
//
//public class Box2DWorldGenerator {
//    public static final float PPM = 100f;
//
//    public Box2DWorldGenerator(World world, TiledMap map) {
//        createCollisionBodies(world, map);
//    }
//
//    private void createCollisionBodies(World world, TiledMap map) {
//        // Process collision objects from Tiled map
//        for (MapObject object : map.getLayers().get("Collisions").getObjects().getByType(TiledMapTileMapObject.class)) {
//            TiledMapTileMapObject tileObject = (TiledMapTileMapObject) object;
//
//            // 1. Create Body Definition
//            BodyDef bdef = new BodyDef();
//            bdef.type = BodyDef.BodyType.StaticBody;
//
//            // 2. Calculate Position and Dimensions
//            float x = tileObject.getX();
//            float y = tileObject.getY();
//            float width = tileObject.getProperties().get("width", Float.class);
//            float height = tileObject.getProperties().get("height", Float.class);
//
//            bdef.position.set(x + width, y + height);
//
//            // 3. Create Body and Shape
//            Body body = world.createBody(bdef);
//            PolygonShape shape = new PolygonShape();
//            shape.setAsBox(width, height);
//
//            // 4. Create Fixture Properly
//            FixtureDef fdef = new FixtureDef();
//            fdef.shape = shape;
//            fdef.friction = 0.5f;
//
//            // Inside createCollisionBodies(), after creating fdef:
//            fdef.filter.categoryBits = CollisionCategories.GROUND_BIT; // I am ground
//            fdef.filter.maskBits = CollisionCategories.PLAYER_BIT;     // I collide with players
//
//            Fixture fixture = body.createFixture(fdef);
//            fixture.setUserData("ground"); // Existing line - keep this
//
//            // 5. Cleanup shape immediately after use
//            shape.dispose();
//        }
//    }
//}
