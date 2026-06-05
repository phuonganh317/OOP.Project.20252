package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class InstructionScreen implements Screen {
    private ShadowShooterGame game;
    private SpriteBatch batch;
    private BitmapFont font;
    private BitmapFont titleFont;
    private GlyphLayout layout;
    private Rectangle backBounds;

    public InstructionScreen(ShadowShooterGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.5f);
        titleFont = new BitmapFont();
        titleFont.getData().setScale(3.0f);
        layout = new GlyphLayout();

        int w = Gdx.graphics.getWidth();
        int h = Gdx.graphics.getHeight();
        backBounds = new Rectangle(w / 2f - 100, 50, 200, 50);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        ScreenRenderUtils.prepareFullScreen(batch);

        if (Gdx.input.justTouched()) {
            float y = Gdx.graphics.getHeight() - Gdx.input.getY();
            if (backBounds.contains(Gdx.input.getX(), y)) {
                game.showHome();
            }
        }

        batch.begin();
        
        titleFont.setColor(Color.CYAN);
        layout.setText(titleFont, "INSTRUCTION");
        titleFont.draw(batch, "INSTRUCTION", (Gdx.graphics.getWidth() - layout.width) / 2f, Gdx.graphics.getHeight() - 50);

        font.setColor(Color.WHITE);
        String text = "Welcome to Shadow Shooter!\n\n" +
                      "- Use your mouse to aim and LEFT CLICK to shoot.\n" +
                      "- Shoot enemies before they escape or hit you.\n" +
                      "- Do NOT shoot the hostages! You will lose HP.\n" +
                      "- Clear all waves to complete a level.\n" +
                      "- If your HP reaches 0, you lose.\n" +
                      "- Manage your ammo carefully.";
        font.draw(batch, text, 100, Gdx.graphics.getHeight() - 150);

        font.setColor(Color.YELLOW);
        layout.setText(font, "Back");
        font.draw(batch, "Back", backBounds.x + (backBounds.width - layout.width) / 2f, backBounds.y + backBounds.height - 10);

        batch.end();
    }

    @Override
    public void resize(int width, int height) {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        titleFont.dispose();
    }
}
