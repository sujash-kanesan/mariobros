package ch.sujash.mariobros.Screens;

import ch.sujash.mariobros.MarioBros;


import ch.sujash.mariobros.Scenes.Hud;
import ch.sujash.mariobros.Sprites.*;
import ch.sujash.mariobros.Tools.B2WorldCreator;
import ch.sujash.mariobros.Tools.WorldContactListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.ArrayDeque;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;

public class PlayScreen implements Screen {
    private MarioBros game;
    private TextureAtlas atlas;
    private OrthographicCamera gamecam;
    private Hud hud;
    private Viewport gamePort;
    private TmxMapLoader mapLoader;
    private TiledMap map;
    private OrthogonalTiledMapRenderer renderer;
    private World world;
    private Box2DDebugRenderer b2dr;
    private B2WorldCreator creator;

    private boolean levelStopped = false;
    private Mario player;
    private Music music;


    private Array<Item> items;
    private LinkedBlockingQueue<ItemDef> itemsToSpawn;

    public PlayScreen(MarioBros game) {

        atlas = new TextureAtlas("Mario_and_Enemies.pack");
        this.game = game;

        gamecam = new OrthographicCamera();
        gamePort = new FitViewport(
            MarioBros.V_WIDTH / MarioBros.PPM,
            MarioBros.V_HEIGHT / MarioBros.PPM,
            gamecam);

        hud = new Hud(game.batch);

        mapLoader = new TmxMapLoader();
        map = mapLoader.load("level1.tmx");

        renderer = new OrthogonalTiledMapRenderer(map, 1 / MarioBros.PPM);
        gamecam.position.set(gamePort.getWorldWidth() / 2, gamePort.getWorldHeight() / 2, 0);

        world = new World(new Vector2(0, -10), true);
        b2dr = new Box2DDebugRenderer();
        creator = new B2WorldCreator(this);

        player = new Mario(world, this);
        world.setContactListener(new WorldContactListener());

        music = MarioBros.manager.get("audio/music/mario_music.ogg", Music.class);
        music.setLooping(true);
        music.play();
        items = new Array<Item>();
        itemsToSpawn = new LinkedBlockingQueue<ItemDef>();


        BodyDef bdef = new BodyDef();
        PolygonShape shape = new PolygonShape();
        FixtureDef fdef = new FixtureDef();
        Body body;
        for (MapObject object : map.getLayers().get(2).getObjects().getByType(RectangleMapObject.class)) {
            Rectangle rect = ((RectangleMapObject) object).getRectangle();

            bdef.type = BodyDef.BodyType.StaticBody;
            bdef.position.set(
                (rect.getX() + rect.getWidth() / 2) / MarioBros.PPM,
                (rect.getY() + rect.getHeight() / 2) / MarioBros.PPM
            );

            body = world.createBody(bdef);

            shape.setAsBox(
                (rect.getWidth() / 2) / MarioBros.PPM,
                (rect.getHeight() / 2) / MarioBros.PPM
            );

            fdef.shape = shape;
            body.createFixture(fdef);
        }

// ---------- Pipes ----------
        for (MapObject object : map.getLayers().get(3).getObjects().getByType(RectangleMapObject.class)) {
            Rectangle rect = ((RectangleMapObject) object).getRectangle();

            bdef.type = BodyDef.BodyType.StaticBody;
            bdef.position.set(
                (rect.getX() + rect.getWidth() / 2) / MarioBros.PPM,
                (rect.getY() + rect.getHeight() / 2) / MarioBros.PPM
            );

            body = world.createBody(bdef);

            shape.setAsBox(
                (rect.getWidth() / 2) / MarioBros.PPM,
                (rect.getHeight() / 2) / MarioBros.PPM
            );

            fdef.shape = shape;
            body.createFixture(fdef);
        }

    }
public void spawnItem(ItemDef idef){
        itemsToSpawn.add(idef);

}

public boolean gameOver(){

    if(player.currentState == Mario.States.DEAD && player.getStateTimer() > 3){
        return true;
    }
   return false;
}


public void  handleSpawningItems(){
    if(!itemsToSpawn.isEmpty()){
        ItemDef idef = itemsToSpawn.poll();
        if(idef.type == Mushroom.class){
           items.add(new Mushroom(this,idef.position.x,idef.position.y));
        }
    }
}
    public TextureAtlas getAtlas() {
        return atlas;
    }

    @Override
    public void show() {

    }

    public void handleInput(float dt) {
        if (player.currentState == Mario.States.FLAG || player.currentState == Mario.States.DEAD)
            return;


        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)
            && Math.abs(player.b2body.getLinearVelocity().y) < 0.01f) {
            player.b2body.applyLinearImpulse(new Vector2(0f, 4f),
                player.b2body.getWorldCenter(), true);
        }

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)
            && player.b2body.getLinearVelocity().x <= 2f) {
            player.b2body.applyLinearImpulse(new Vector2(0.1f, 0f),
                player.b2body.getWorldCenter(), true);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)
            && player.b2body.getLinearVelocity().x >= -2f) {
            player.b2body.applyLinearImpulse(new Vector2(-0.1f, 0f),
                player.b2body.getWorldCenter(), true);
        }
    }

    public void update(float dt) {
        handleInput(dt);
        handleSpawningItems();

        world.step(1/60f, 6, 2);

        if (!player.isDead() && player.b2body.getPosition().y < 2f / MarioBros.PPM) {
            player.timeUpDie();
        }

        if (!levelStopped && player.currentState == Mario.States.FLAG) {
            levelStopped = true;
            hud.setPaused(true);
            hud.startTimeBonus();
        }


        player.update(dt);
        for (Enemy enemy : creator.getEnemies()) {
            if (!levelStopped) {
                enemy.update(dt);
                if (enemy.getX() < player.getX() + 224 / MarioBros.PPM) enemy.b2body.setActive(true);
            } else {
                enemy.b2body.setLinearVelocity(0, enemy.b2body.getLinearVelocity().y);
                enemy.b2body.setActive(false);
            }
        }


        for (Item item : items) if (!levelStopped) item.update(dt);

        hud.update(dt);


        if (!levelStopped && hud.isTimeUp() && player.currentState != Mario.States.DEAD) {
            player.timeUpDie();
        }


        if (player.currentState != Mario.States.DEAD && !levelStopped) {
            gamecam.position.x = player.b2body.getPosition().x;
        }

        gamecam.update();
        renderer.setView(gamecam);

        if (levelStopped && hud.isBonusDone()) {
            game.setScreen(new GameWinScreen(game, hud.getScore()));
            dispose();
            return;
        }


    }

    @Override
    public void render(float delta) {
        update(delta);
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        renderer.render();

        b2dr.render(world, gamecam.combined);

        game.batch.setProjectionMatrix(gamecam.combined);
        game.batch.begin();
        player.draw(game.batch);
        for (Enemy enemy : creator.getEnemies()) {
            enemy.draw(game.batch);
        }
        for (Item item : items) item.draw(game.batch);
        game.batch.end();

        game.batch.setProjectionMatrix(hud.stage.getCamera().combined);
        hud.stage.draw();

        if(gameOver()){
            game.setScreen(new GameOverScreen(game));
            dispose();
        }
    }

    @Override
    public void resize(int width, int height) {
        gamePort.update(width, height);
    }

    public TiledMap getMap() {
        return map;
    }

    public World getWorld() {
        return world;
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {

    }
}

