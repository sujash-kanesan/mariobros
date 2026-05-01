package ch.sujash.mariobros.Tools;

import ch.sujash.mariobros.MarioBros;
import ch.sujash.mariobros.Screens.PlayScreen;
import ch.sujash.mariobros.Sprites.*;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileSet;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;

public class B2WorldCreator {
    private Array<Turtle> turtles;

    public Array<Goomba> getGoombas() {
        return goombas;
    }

    private Array<Goomba> goombas;
    public B2WorldCreator(PlayScreen screen) {
        World world = screen.getWorld();
        TiledMap map = screen.getMap();


        BodyDef bdef = new BodyDef();
        PolygonShape shape = new PolygonShape();
        FixtureDef fdef = new FixtureDef();
        Body body;

        // ---------- Ground (Layer 2) ----------
        for (MapObject object : map.getLayers().get(2)
            .getObjects().getByType(RectangleMapObject.class)) {

            Rectangle rect = ((RectangleMapObject) object).getRectangle();

            bdef.type = BodyDef.BodyType.StaticBody;
            bdef.position.set(
                (rect.getX() + rect.getWidth()  / 2f) / MarioBros.PPM,
                (rect.getY() + rect.getHeight() / 2f) / MarioBros.PPM);

            body = world.createBody(bdef);

            shape.setAsBox(rect.getWidth()  / 2f / MarioBros.PPM,
                rect.getHeight() / 2f / MarioBros.PPM);

            fdef.shape = shape;
            body.createFixture(fdef);
        }
        //create pipe bodies/fixtures
        for(MapObject object : map.getLayers().get(3).getObjects().getByType(RectangleMapObject.class)){
            Rectangle rect = ((RectangleMapObject) object).getRectangle();
            bdef.type = BodyDef.BodyType.StaticBody;
            bdef.position.set((rect.getX() + rect.getWidth() / 2) / MarioBros.PPM, (rect.getY() + rect.getHeight() / 2) / MarioBros.PPM);
            body = world.createBody(bdef);
            shape.setAsBox(rect.getWidth() / 2 / MarioBros.PPM, rect.getHeight() / 2 / MarioBros.PPM);
            fdef.shape = shape;
            fdef.filter.categoryBits = MarioBros.OBJECT_BIT;
            body.createFixture(fdef);
        }

        for (MapObject o : map.getLayers().get("Flag")
            .getObjects().getByType(RectangleMapObject.class)) {

            Rectangle r = ((RectangleMapObject)o).getRectangle();

            // benutze die bereits vorhandenen Variablen bdef, body, fdef
            bdef.type = BodyDef.BodyType.StaticBody;
            bdef.position.set((r.x + r.width/2)/MarioBros.PPM, (r.y + r.height/2)/MarioBros.PPM);
            body = world.createBody(bdef);

            PolygonShape box = new PolygonShape();
            box.setAsBox(r.width/2/MarioBros.PPM, r.height/2/MarioBros.PPM);

            fdef.shape = box;
            fdef.isSensor = true;
            fdef.filter.categoryBits = MarioBros.FLAG_BIT;

            body.createFixture(fdef).setUserData(new FlagData(
                (r.x + r.width/2)/MarioBros.PPM,  // poleX
                r.y/MarioBros.PPM                 // bottomY
            ));

            box.dispose();
        }
        // ---------- Bricks (Layer 5) ----------
        for (MapObject object : map.getLayers().get(5)
            .getObjects().getByType(RectangleMapObject.class)) {
            Rectangle rect = ((RectangleMapObject) object).getRectangle();
            new Brick(screen, object);
        }

        // ---------- Coins (Layer 4) ----------
        for (MapObject object : map.getLayers().get(4)
            .getObjects().getByType(RectangleMapObject.class)) {
            Rectangle rect = ((RectangleMapObject) object).getRectangle();
            new Coin(screen, object);
        }
        goombas = new Array<Goomba>();
        for (MapObject object : map.getLayers().get(6)
            .getObjects().getByType(RectangleMapObject.class)) {
            Rectangle rect = ((RectangleMapObject) object).getRectangle();
         goombas.add(new Goomba(screen, rect.getX()/MarioBros.PPM, rect.getY() / MarioBros.PPM ));
        }
        turtles = new Array<Turtle>();
        for (MapObject object : map.getLayers().get(7)
            .getObjects().getByType(RectangleMapObject.class)) {
            Rectangle rect = ((RectangleMapObject) object).getRectangle();
            turtles.add(new Turtle(screen, rect.getX()/MarioBros.PPM, rect.getY() / MarioBros.PPM ));
        }

    }


public Array<Enemy> getEnemies() {
        Array<Enemy> enemies = new Array<Enemy>();
        enemies.addAll(goombas);
        enemies.addAll(turtles);
        return enemies;



}

}

