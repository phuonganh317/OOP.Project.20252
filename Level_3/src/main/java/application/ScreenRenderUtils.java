package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public final class ScreenRenderUtils {
    private ScreenRenderUtils() {
    }

    public static void prepareFullScreen(SpriteBatch batch) {
        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    }
}
