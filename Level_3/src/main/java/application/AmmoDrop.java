package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class AmmoDrop {
    private static final int SOURCE_FRAME_SIZE = 128;
    private static final float SIZE = 96f;
    private static final float FALL_SPEED = 68f;

    private final Texture texture;
    private final TextureRegion region;
    private final Rectangle bounds;
    private float x;
    private float y;
    private boolean active = true;

    public AmmoDrop(float startX, float startY, int variant) {
        texture = new Texture(Gdx.files.internal(AssetPaths.AMMO_DROP_SHEET));
        int frameX = (variant % 2) * SOURCE_FRAME_SIZE;
        int frameY = (variant / 2) * SOURCE_FRAME_SIZE;
        region = new TextureRegion(texture, frameX, frameY, SOURCE_FRAME_SIZE, SOURCE_FRAME_SIZE);
        x = startX;
        y = startY;
        bounds = new Rectangle(x + 14f, y + 16f, SIZE - 28f, SIZE - 28f);
    }

    public void update(float deltaTime) {
        if (!active) return;
        y -= FALL_SPEED * deltaTime;
        x += MathUtils.sin(y * 0.035f) * 18f * deltaTime;
        bounds.setPosition(x + 14f, y + 16f);
        if (y + SIZE < 0f) {
            active = false;
        }
    }

    public void draw(SpriteBatch batch) {
        if (!active) return;
        batch.draw(region, x, y, SIZE, SIZE);
    }

    public boolean hit(float aimX, float aimY) {
        if (!active || !bounds.contains(aimX, aimY)) return false;
        active = false;
        return true;
    }

    public boolean isActive() {
        return active;
    }

    public void dispose() {
        texture.dispose();
    }
}
