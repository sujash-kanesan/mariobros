package ch.sujash.mariobros.Sprites;

import ch.sujash.mariobros.MarioBros;
import ch.sujash.mariobros.Screens.PlayScreen;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.physics.box2d.Fixture;

public class Flag extends InteractiveTileObject {
    public Flag(PlayScreen screen, MapObject object) {
        super(screen, object);
        fixture.setUserData(this);
        setCategoryFilter(MarioBros.FLAG_BIT);
        fixture.setSensor(true); // nur auslösen, nicht blocken
    }

    @Override public void onHeadHit(Mario mario) { /* nicht benutzt */ }

    public void onTouch(Mario mario) {
        // Pole-x übernehmen, unten bis Bodenkante rutschen lassen
        float poleX = body.getPosition().x;
        float bottomY = (bounds.y) / MarioBros.PPM;
        mario.onFlag(poleX, bottomY);
    }
}
