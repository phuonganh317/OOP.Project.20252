package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class InstructionScreen implements Screen {
    private final ShadowShooterGame game;
    private SpriteBatch batch;
    private Texture background;
    private Rectangle backBounds;

    public InstructionScreen(ShadowShooterGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        background = new Texture(AssetPaths.UI_INSTRUCTION);
        backBounds = new Rectangle();
        updateButtonBounds(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        ScreenRenderUtils.prepareFullScreen(batch);

        if (Gdx.input.justTouched()) {
            float y = Gdx.graphics.getHeight() - Gdx.input.getY();
            if (backBounds.contains(Gdx.input.getX(), y)) {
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

    private void updateButtonBounds(int width, int height) {
        setImageButtonBounds(backBounds, width, height, 760f, 948f, 400f, 82f);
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
        batch.dispose();
        background.dispose();
    }
}
