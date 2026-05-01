package ch.sujash.mariobros.Scenes;

import ch.sujash.mariobros.MarioBros;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.graphics.Color;

public class Hud implements Disposable {

    private boolean paused = false;
    private boolean bonusCounting = false;
    private float bonusTick = 0f;
    private static final float BONUS_TICK_RATE = 1f / 30f; // 30 Ticks/Sek.
    private static final int BONUS_POINTS_PER_TICK = 50;


    public Stage stage;
    private Viewport viewport;
    private Integer worldTimer;
    private float timeCount;
    private static Integer score;
    Label countdownLabel;
    static Label  scoreLabel;
    Label timeLabel;
    Label levelLabel;
    Label worldLabel;
    Label marioLabel;

    public Hud(SpriteBatch sb) {
        worldTimer = 300;
        timeCount = 0;
        score = 0;
        viewport = new FitViewport(MarioBros.V_WIDTH, MarioBros.V_HEIGHT, new OrthographicCamera());
        stage = new Stage(viewport, sb);
        Table table = new Table();
        table.top();
        table.setFillParent(true);
        countdownLabel = new Label(String.format("%03d", worldTimer), new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        scoreLabel = new Label(String.format("%06d", score), new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        timeLabel = new Label("TIME", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        levelLabel = new Label("1-1", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        worldLabel = new Label("WORLD", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        marioLabel = new Label("MARIO", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        table.add(marioLabel).expandX().padTop(10);
        table.add(worldLabel).expandX().padTop(10);
        table.add(timeLabel).expandX().padTop(10);
        table.row();
        table.add(scoreLabel).expandX();
        table.add(levelLabel).expandX();
        table.add(countdownLabel).expandX();

        stage.addActor(table);


    }
    public boolean isTimeUp() { return worldTimer <= 0; }
    public void setPaused(boolean p) { paused = p; }
    public void startTimeBonus() { paused = true; bonusCounting = true; }  // Start beim Zieleinlauf
    public boolean isBonusDone() { return !bonusCounting; }
    public int getTime() { return worldTimer; } // falls benötigt
    public int getScore() { return score; }
    public void update(float dt) {
        if (!bonusCounting && !paused) {
            timeCount += dt;
            if (timeCount >= 1f) {
                worldTimer--;
                countdownLabel.setText(String.format("%03d", worldTimer));
                timeCount = 0f;
            }
            return;
        }


        if (bonusCounting) {
            bonusTick += dt;
            while (bonusTick >= BONUS_TICK_RATE && worldTimer > 0) {
                worldTimer--;
                countdownLabel.setText(String.format("%03d", worldTimer));
                addScore(BONUS_POINTS_PER_TICK);
                bonusTick -= BONUS_TICK_RATE;
            }
            if (worldTimer <= 0) {
                bonusCounting = false;
            }
        }
    }
    public  static void addScore(int value) {
        score += value;
        scoreLabel.setText(String.format("%06d", score));
}
    @Override
    public void dispose() {
        stage.dispose();
}

}

