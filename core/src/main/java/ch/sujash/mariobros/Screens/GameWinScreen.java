package ch.sujash.mariobros.Screens;

import ch.sujash.mariobros.MarioBros;
import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.viewport.*;

public class GameWinScreen implements Screen {
    private final Stage stage;
    private final Game game;

    public GameWinScreen(Game game, int finalScore) {
        this.game = game;
        Viewport vp = new FitViewport(MarioBros.V_WIDTH, MarioBros.V_HEIGHT, new OrthographicCamera());
        stage = new Stage(vp, ((MarioBros)game).batch);

        Label.LabelStyle font = new Label.LabelStyle(new BitmapFont(), Color.WHITE);
        Table t = new Table(); t.setFillParent(true); t.center();
        t.add(new Label("YOU WIN!", font)).padBottom(12).row();
        t.add(new Label("Score: " + String.format("%06d", finalScore), font)).padBottom(12).row();
        t.add(new Label("Click to Play Again", font));
        stage.addActor(t);
    }

    @Override public void render(float delta){
        if (Gdx.input.justTouched()){
            game.setScreen(new PlayScreen((MarioBros)game));
            dispose();
        }
        Gdx.gl.glClearColor(0,0,0,1); Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.draw();
    }
    @Override public void dispose(){ stage.dispose(); }
    @Override public void show(){} @Override public void resize(int w,int h){}
    @Override public void pause(){} @Override public void resume(){} @Override public void hide(){}
}
