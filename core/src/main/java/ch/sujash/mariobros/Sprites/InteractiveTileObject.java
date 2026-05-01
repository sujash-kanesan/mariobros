package ch.sujash.mariobros.Sprites;

import ch.sujash.mariobros.MarioBros;
import ch.sujash.mariobros.Screens.PlayScreen;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.math.Rectangle;
import java.awt.*;

public abstract class InteractiveTileObject {
    protected World world;
    protected TiledMap map;
    protected Rectangle bounds;
    protected Body body;
    protected PlayScreen screen;
    protected MapObject object;

    protected Fixture fixture;

    public InteractiveTileObject(PlayScreen screen, MapObject object) {
        this.screen = screen;
        this.object = object;
        this.bounds = ((RectangleMapObject) object ).getRectangle();
        this.world = screen.getWorld();
        this.map = screen.getMap();
        BodyDef bdef = new BodyDef();
        FixtureDef fdef = new FixtureDef();
        PolygonShape shape = new PolygonShape();
        bdef.type = BodyDef.BodyType.StaticBody;
        bdef.position.set(
            (bounds.x + bounds.width / 2f) / MarioBros.PPM,
            (bounds.y + bounds.height / 2f) / MarioBros.PPM
        );
        body = world.createBody(bdef);
        shape.setAsBox(
            (bounds.width / 2f) / MarioBros.PPM,
            (bounds.height / 2f) / MarioBros.PPM
        );
        fdef.shape = shape;
        fixture = body.createFixture(fdef);

    }

    public abstract void onHeadHit(Mario mario);
    public  void setCategoryFilter(short filterBit){
        Filter filter = new Filter();
        filter.categoryBits = filterBit;
        fixture.setFilterData(filter);
    };
    public TiledMapTileLayer.Cell getCell( ){
        TiledMapTileLayer layer = (TiledMapTileLayer) map.getLayers().get(1);
        return layer.getCell((int)(body.getPosition().x * MarioBros.PPM /16),
            (int)(body.getPosition().y * MarioBros.PPM / 16));
    }
}
