package ch.sujash.mariobros.Sprites;

import com.badlogic.gdx.math.Vector2;

import java.util.Vector;

public class ItemDef {
    public Vector2 position;
    public Class<?> type;

public ItemDef(Vector2 position,Class<?> type){
    this.position=position;
    this.type=type;
}
}
