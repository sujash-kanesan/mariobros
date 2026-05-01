package ch.sujash.mariobros.Sprites;

import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import ch.sujash.mariobros.MarioBros;
import ch.sujash.mariobros.Screens.PlayScreen;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Mario extends Sprite {


    public enum States {FALLING, JUMPING, STANDING, RUNNING, GROWING, DEAD, FLAG}
    private static final float FLAG_RENDER_OFFSET_X = -3 / MarioBros.PPM;



    private Animation<TextureRegion> flagSlide;
    private float flagPoleX, flagBottomY;
    private float flagWait;
    private boolean flagSliding;


    public States currentState;
    public States previousState;

    public World world;
    public Body b2body;
    private boolean marioIsBig;
    private TextureRegion marioStand;
    private Animation<TextureRegion> marioRun;
    private TextureRegion marioJump;



    private boolean queuedFlag = false;
    private float queuedPoleX, queuedBottomY;

    // BIG Mario

    private boolean runGrowAnimation;
    private TextureRegion bigMarioStand;
    private TextureRegion bigMarioJump;
    private Animation<TextureRegion> bigMarioRun;
    private Animation<TextureRegion> growMario;

    private boolean marioIsDead;
    private TextureRegion marioDead;

    private float stateTimer;
    private boolean runningRight;
    private boolean timeToDefineBigMario;
    private boolean timeToRedefineMario;

    public Mario(World world, PlayScreen screen) {
        this.world = world;
        currentState = States.STANDING;
        previousState = States.STANDING;
        stateTimer = 0f;
        runningRight = true;

        // Little Mario RUN
        Array<TextureRegion> frames = new Array<>();
        for (int i = 0; i < 4; i++) {
            frames.add(new TextureRegion(screen.getAtlas().findRegion("little_mario"), i * 16, 0, 16, 16));
        }
        marioRun = new Animation<>(0.1f, frames, Animation.PlayMode.LOOP);

        // Big Mario RUN
        frames.clear();
        for (int i = 0; i < 4; i++) {
            frames.add(new TextureRegion(screen.getAtlas().findRegion("big_mario"), i * 16, 0, 16, 32));
        }
        bigMarioRun = new Animation<>(0.1f, frames, Animation.PlayMode.LOOP);

        // Grow animation
        frames.clear();
        frames.add(new TextureRegion(screen.getAtlas().findRegion("big_mario"), 240, 0, 16, 32));
        frames.add(new TextureRegion(screen.getAtlas().findRegion("little_mario"), 0, 0, 16, 16));
        frames.add(new TextureRegion(screen.getAtlas().findRegion("big_mario"), 240, 0, 16, 32));
        frames.add(new TextureRegion(screen.getAtlas().findRegion("little_mario"), 0, 0, 16, 16));
        growMario = new Animation<>(0.2f, frames);

        // Single jump frames
        marioJump = new TextureRegion(screen.getAtlas().findRegion("little_mario"), 80, 0, 16, 16);
        bigMarioJump = new TextureRegion(screen.getAtlas().findRegion("big_mario"), 80, 0, 16, 32);


        // Standing
        marioStand = new TextureRegion(screen.getAtlas().findRegion("little_mario"), 0, 0, 16, 16);
        bigMarioStand = new TextureRegion(screen.getAtlas().findRegion("big_mario"), 0, 0, 16, 32);

        marioDead = new TextureRegion(screen.getAtlas().findRegion("little_mario"), 96, 0, 16, 16);

        flagSlide = new Animation<>(0.15f,
            new TextureRegion(screen.getAtlas().findRegion("little_mario"), /*x1*/112, /*y*/0, 16, 16),
            new TextureRegion(screen.getAtlas().findRegion("little_mario"), /*x2*/128, 0, 16, 16)
        );

        defineMario();
        setBounds(0, 0, 16 / MarioBros.PPM, 16 / MarioBros.PPM);
        setRegion(marioStand);
    }

    public void grow() {
        runGrowAnimation = true;
        marioIsBig = true;
        timeToDefineBigMario = true;
        setBounds(getX(), getY(), getWidth(), getHeight() * 2f);
        MarioBros.manager.get("audio/sounds/powerup.wav", Sound.class).play();
    }

    public void update(float dt) {
        if (queuedFlag) {
            queuedFlag = false;
            grabFlag(queuedPoleX, queuedBottomY);
        }


        if (currentState == States.FLAG) {

            b2body.setTransform(flagPoleX, b2body.getPosition().y, 0);

            if (!flagSliding) {
                flagWait -= dt;
                if (flagWait <= 0f) {
                    flagSliding = true;
                    stateTimer = 0;
                }
            } else {

                float newY = b2body.getPosition().y - 1.6f * dt;
                if (newY <= flagBottomY + getHeight() / 2f) {

                    b2body.setGravityScale(1);
                    b2body.setTransform(flagPoleX, flagBottomY + getHeight() / 2f, 0);
                    b2body.setLinearVelocity(1.8f, 0);
                    currentState = States.RUNNING;
                    return;
                }
                b2body.setTransform(flagPoleX, newY, 0);
            }
        }

        float offX = (currentState == States.FLAG) ? FLAG_RENDER_OFFSET_X : 0f;

        if (marioIsBig) {
            setPosition(
                b2body.getPosition().x - getWidth()/2f + offX,
                b2body.getPosition().y - getHeight()/2f - 6f / MarioBros.PPM
            );
        } else {
            setPosition(
                b2body.getPosition().x - getWidth()/2f + offX,
                b2body.getPosition().y - getHeight()/2f
            );
        }


        setRegion(getFrame(dt));

        if (timeToDefineBigMario) defineBigMario();
        if (timeToRedefineMario) redefineMario();


    }

    public boolean isBig() {
        return marioIsBig;
    }

    private TextureRegion getFrame(float dt) {
        currentState = getState();
        TextureRegion region;

        switch (currentState) {
            case FLAG:
                region = flagSlide.getKeyFrame(stateTimer, true); // <- NEU
                break;
            case DEAD:    region = marioDead; break;
            case GROWING: region = growMario.getKeyFrame(stateTimer);
                if (growMario.isAnimationFinished(stateTimer)) runGrowAnimation = false;
                break;
            case JUMPING: region = marioIsBig ? bigMarioJump : marioJump; break;
            case RUNNING: region = marioIsBig ? bigMarioRun.getKeyFrame(stateTimer,true)
                : marioRun.getKeyFrame(stateTimer,true); break;
            default:      region = marioIsBig ? bigMarioStand : marioStand; break;
        }

        // beim Flaggen-Slide nicht horizontal flippen
        if (currentState != States.FLAG) {
            if ((b2body.getLinearVelocity().x < 0 || !runningRight) && !region.isFlipX()) {
                region.flip(true, false);
                runningRight = false;
            } else if ((b2body.getLinearVelocity().x > 0 || runningRight) && region.isFlipX()) {
                region.flip(true, false);
                runningRight = true;
            }
        }

        stateTimer = (currentState == previousState) ? stateTimer + dt : 0f;
        previousState = currentState;
        return region;
    }

    private States getState() {
        if (marioIsDead) return States.DEAD;
        if (currentState == States.FLAG) return States.FLAG; // <- wichtig
        if (runGrowAnimation) return States.GROWING;
        if (b2body.getLinearVelocity().y > 0 || (b2body.getLinearVelocity().y < 0 && previousState == States.JUMPING)) return States.JUMPING;
        if (b2body.getLinearVelocity().y < 0) return States.FALLING;
        if (b2body.getLinearVelocity().x != 0) return States.RUNNING;
        return States.STANDING;
    }

    public void defineBigMario() {
        Vector2 currentPosition = b2body.getPosition();
        world.destroyBody(b2body);

        BodyDef bdef = new BodyDef();
        bdef.position.set(currentPosition.add(0, 10 / MarioBros.PPM));
        bdef.type = BodyDef.BodyType.DynamicBody;
        b2body = world.createBody(bdef);

        FixtureDef fdef = new FixtureDef();
        CircleShape shape = new CircleShape();
        shape.setRadius(6 / MarioBros.PPM);
        fdef.filter.categoryBits = MarioBros.MARIO_BIT;
        fdef.filter.maskBits = MarioBros.GROUND_BIT
            | MarioBros.BRICK_BIT
            | MarioBros.COIN_BIT
            | MarioBros.ENEMY_BIT
            | MarioBros.OBJECT_BIT
            | MarioBros.ENEMY_HEAD_BIT
            | MarioBros.ITEM_BIT
            | MarioBros.FLAG_BIT; ;

        fdef.shape = shape;
        b2body.createFixture(fdef).setUserData(this);
        shape.setPosition(new Vector2(0, -14 / MarioBros.PPM));
        b2body.createFixture(fdef).setUserData(this);
        shape.dispose();

        // Kopf-Sensor
        EdgeShape head = new EdgeShape();
        head.set(new Vector2(-2 / MarioBros.PPM, 6 / MarioBros.PPM),
            new Vector2(2 / MarioBros.PPM, 6 / MarioBros.PPM));
        fdef.filter.categoryBits = MarioBros.MARIO_HEAD_BIT;
        fdef.shape = head;
        fdef.isSensor = true;
        b2body.createFixture(fdef).setUserData(this);
        head.dispose();
        timeToDefineBigMario = false;
    }

    public void hit(Enemy enemy) {
        if (enemy instanceof Turtle && ((Turtle) enemy).getCurrentState() == Turtle.State.STANDING_SHELL) {
            ((Turtle) enemy).kick(this.getX() <= enemy.getX() ? Turtle.KICK_RIGHT_SPEED : Turtle.KICK_LEFT_SPEED);
        } else {
            if (marioIsBig) {
                marioIsBig = false;
                timeToRedefineMario = true;
                setBounds(getX(), getY(), getWidth(), getHeight() / 2);
                MarioBros.manager.get("audio/sounds/powerdown.wav", Sound.class).play();
            } else {
                MarioBros.manager.get("audio/music/mario_music.ogg", Music.class).stop();
                MarioBros.manager.get("audio/sounds/mariodie.wav", Sound.class).play();

                marioIsDead = true;

                Filter fliter = new Filter();
                fliter.maskBits = MarioBros.NOTHING_BIT;
                for (Fixture fixture : b2body.getFixtureList())
                    fixture.setFilterData(fliter);
                b2body.applyLinearImpulse(new Vector2(0, 4f), b2body.getWorldCenter(), true);

            }
        }
    }

    public boolean isDead() {
        return marioIsDead;

    }

    public float getStateTimer() {
        return stateTimer;
    }

    public void redefineMario() {
        Vector2 position = b2body.getPosition();
        world.destroyBody(b2body);

        BodyDef bdef = new BodyDef();
        bdef.position.set(position);

        bdef.type = BodyDef.BodyType.DynamicBody;
        b2body = world.createBody(bdef);

        FixtureDef fdef = new FixtureDef();
        CircleShape shape = new CircleShape();
        shape.setRadius(6 / MarioBros.PPM);
        fdef.filter.categoryBits = MarioBros.MARIO_BIT;
        fdef.filter.maskBits = MarioBros.GROUND_BIT
            | MarioBros.BRICK_BIT
            | MarioBros.COIN_BIT
            | MarioBros.ENEMY_BIT
            | MarioBros.OBJECT_BIT
            | MarioBros.ENEMY_HEAD_BIT
            | MarioBros.ITEM_BIT
            | MarioBros.FLAG_BIT;

        fdef.shape = shape;
        b2body.createFixture(fdef).setUserData(this);
        shape.dispose();

        // Kopf-Sensor
        EdgeShape head = new EdgeShape();
        head.set(new Vector2(-2 / MarioBros.PPM, 6 / MarioBros.PPM),
            new Vector2(2 / MarioBros.PPM, 6 / MarioBros.PPM));
        fdef.filter.categoryBits = MarioBros.MARIO_HEAD_BIT;
        fdef.shape = head;
        fdef.isSensor = true;
        b2body.createFixture(fdef).setUserData(this);
        head.dispose();
        timeToRedefineMario = false;

    }

    public void onFlag(float poleX, float bottomY) {
        currentState = States.FLAG;
        // an die Stange „kleben“ und runter rutschen
        b2body.setTransform(poleX, b2body.getPosition().y, 0);
        b2body.setLinearVelocity(0, -1.2f);
        this.flagBottomY = bottomY; // als Feld anlegen
    }


    public void grabFlag(float poleX, float bottomY) {
        currentState = States.FLAG;
        flagPoleX = poleX;
        flagBottomY = bottomY;
        flagWait = 2f;
        flagSliding = false;

        stateTimer = 0;
        runningRight = false;

        // an die Stange „kleben“
        b2body.setLinearVelocity(0, 0);
        b2body.setGravityScale(0);
        b2body.setTransform(flagPoleX, b2body.getPosition().y, 0);
    }

    public void queueGrabFlag(float poleX, float bottomY){
        queuedFlag = true;
        queuedPoleX = poleX;
        queuedBottomY = bottomY;
    }
    public void timeUpDie() {
        if (marioIsDead) return;
        MarioBros.manager.get("audio/music/mario_music.ogg", Music.class).stop();
        MarioBros.manager.get("audio/sounds/mariodie.wav", Sound.class).play();
        marioIsDead = true;
        Filter f = new Filter(); f.maskBits = MarioBros.NOTHING_BIT;
        for (Fixture fx : b2body.getFixtureList()) fx.setFilterData(f);
        b2body.applyLinearImpulse(new Vector2(0, 4f), b2body.getWorldCenter(), true);
    }
    private void defineMario() {
        BodyDef bdef = new BodyDef();
        bdef.position.set(32 / MarioBros.PPM, 32 / MarioBros.PPM);
        bdef.type = BodyDef.BodyType.DynamicBody;
        b2body = world.createBody(bdef);

        FixtureDef fdef = new FixtureDef();
        CircleShape shape = new CircleShape();
        shape.setRadius(6 / MarioBros.PPM);
        fdef.filter.categoryBits = MarioBros.MARIO_BIT;
        fdef.filter.maskBits = MarioBros.GROUND_BIT
            | MarioBros.BRICK_BIT
            | MarioBros.COIN_BIT
            | MarioBros.ENEMY_BIT
            | MarioBros.OBJECT_BIT
            | MarioBros.ENEMY_HEAD_BIT
            | MarioBros.ITEM_BIT
            | MarioBros.FLAG_BIT;
        fdef.shape = shape;
        b2body.createFixture(fdef).setUserData(this);
        shape.dispose();

        // Kopf-Sensor
        EdgeShape head = new EdgeShape();
        head.set(new Vector2(-2 / MarioBros.PPM, 6 / MarioBros.PPM),
            new Vector2(2 / MarioBros.PPM, 6 / MarioBros.PPM));
        fdef.filter.categoryBits = MarioBros.MARIO_HEAD_BIT;
        fdef.shape = head;
        fdef.isSensor = true;
        b2body.createFixture(fdef).setUserData(this);
        head.dispose();
    }
}

