package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class CongratulationsScreen implements Screen {
    private ShadowShooterGame game;
    private int completedLevel;
    private float inputDelayTimer = 0f;
    
    private SpriteBatch batch;
    private Texture background;
    
    private Rectangle nextLevelBounds;
    private Rectangle exitBounds;

    public CongratulationsScreen(ShadowShooterGame game, int completedLevel) {
        this.game = game;
        this.completedLevel = completedLevel;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        background = new Texture(backgroundPath());
        nextLevelBounds = new Rectangle();
        exitBounds = new Rectangle();
        updateButtonBounds(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override
    public void render(float delta) {
        inputDelayTimer += delta;
        Gdx.gl.glClearColor(0, 0.2f, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        ScreenRenderUtils.prepareFullScreen(batch);

        if (inputDelayTimer > 0.5f && Gdx.input.justTouched()) {
            float y = Gdx.graphics.getHeight() - Gdx.input.getY();
            
            if (nextLevelBounds.contains(Gdx.input.getX(), y)) {
                if (completedLevel < 3) {
                    game.startLevel(completedLevel + 1);
                } else {
                    game.startLevel(1);
                }
            } else if (exitBounds.contains(Gdx.input.getX(), y)) {
                game.showHome();
            }
        }

        batch.begin();
        batch.draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        updateButtonBounds(width, height);
    }

    private String backgroundPath() {
        if (completedLevel == 1) return AssetPaths.UI_WIN_LEVEL_1;
        if (completedLevel == 2) return AssetPaths.UI_WIN_LEVEL_2;
        return AssetPaths.UI_WIN_LEVEL_3;
    }

    private void updateButtonBounds(int width, int height) {
        if (completedLevel < 3) {
            setImageButtonBounds(nextLevelBounds, width, height, 985f, 735f, 415f, 225f);
            setImageButtonBounds(exitBounds, width, height, 1360f, 735f, 420f, 225f);
        } else {
            setImageButtonBounds(nextLevelBounds, width, height, 850f, 1280f, 510f, 220f);
            setImageButtonBounds(exitBounds, width, height, 1390f, 1280f, 510f, 220f);
        }
    }

    private void setImageButtonBounds(Rectangle target, int screenWidth, int screenHeight,
                                      float imageX, float imageTopY, float imageWidth, float imageHeight) {
        float sourceWidth = background.getWidth();
        float sourceHeight = background.getHeight();
        target.set(
                screenWidth * imageX / sourceWidth,
                screenHeight * (sourceHeight - imageTopY - imageHeight) / sourceHeight,
                screenWidth * imageWidth / sourceWidth,
                screenHeight * imageHeight / sourceHeight
        );
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        background.dispose();
    }
}
