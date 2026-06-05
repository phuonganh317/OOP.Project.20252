package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class HomeScreen implements Screen {
    private ShadowShooterGame game;
    private SpriteBatch batch;
    private Texture background;

    private Rectangle playBounds;
    private Rectangle instructionBounds;
    private Rectangle exitBounds;

    public HomeScreen(ShadowShooterGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        background = new Texture(AssetPaths.UI_HOME);
        playBounds = new Rectangle();
        instructionBounds = new Rectangle();
        exitBounds = new Rectangle();
        updateButtonBounds(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        ScreenRenderUtils.prepareFullScreen(batch);

        if (Gdx.input.justTouched()) {
            float y = Gdx.graphics.getHeight() - Gdx.input.getY();
            if (playBounds.contains(Gdx.input.getX(), y)) {
                game.startLevel(1);
            } else if (instructionBounds.contains(Gdx.input.getX(), y)) {
                game.showInstructions();
            } else if (exitBounds.contains(Gdx.input.getX(), y)) {
                Gdx.app.exit();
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

    private void updateButtonBounds(int width, int height) {
        setImageButtonBounds(playBounds, width, height, 560f, 735f, 1045f, 225f);
        setImageButtonBounds(instructionBounds, width, height, 560f, 985f, 1045f, 225f);
        setImageButtonBounds(exitBounds, width, height, 560f, 1245f, 1045f, 225f);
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
