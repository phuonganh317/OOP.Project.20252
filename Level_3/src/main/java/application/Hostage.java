package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

/**
 * Con Tin – Level 3
 * Không phải kẻ địch. Xuất hiện để gây nhiễu tầm nhìn.
 * Nếu người chơi bắn trúng → mất HP.
 */
public class Hostage {

    private Texture textureRight;
    private Texture textureLeft;
    private Texture currentTexture;
    
    private float x, y;
    private boolean alive   = true;
    private boolean isVisible = false;
    private float stateTimer = 0f;

    private float width  = 80f;
    private float height = 100f;

    private final Rectangle bounds;

    private static final float LEFT_BOUND  = 30f;
    private static final float RIGHT_BOUND = 830f;

    public Hostage(float startX, float startY) {
        this(startX, startY, "hostage.png", "hostage.png");
    }

    public Hostage(float startX, float startY, String texRight, String texLeft) {
        this.y = startY;

        textureRight = new Texture(Gdx.files.internal(texRight));
        textureLeft  = new Texture(Gdx.files.internal(texLeft));
        currentTexture = textureRight;
        
        // Bắt đầu ở trạng thái trốn
        this.isVisible = false;
        this.stateTimer = MathUtils.random(1f, 3f);
        this.x = MathUtils.random(LEFT_BOUND, RIGHT_BOUND - width);
        
        this.bounds = new Rectangle(x, y, width, height);
    }

    public void update(float deltaTime) {
        if (!alive) return;
        stateTimer -= deltaTime;
        if (stateTimer <= 0) {
            isVisible = !isVisible;
            if (isVisible) {
                // Hiện lên ở vị trí ngẫu nhiên
                x = MathUtils.random(LEFT_BOUND, RIGHT_BOUND - width);
                bounds.setPosition(x, y);
                currentTexture = MathUtils.randomBoolean() ? textureRight : textureLeft;
                stateTimer = MathUtils.random(1.5f, 3f);
            } else {
                stateTimer = MathUtils.random(2f, 4f);
            }
        }
    }

    public void draw(SpriteBatch batch) {
        if (!alive || !isVisible) return;
        
        // Tạo hiệu ứng chớp nháy màu sắc rực rỡ (từ Vàng sang Trắng)
        float pulse = (MathUtils.sin(stateTimer * 15f) + 1f) / 2f; 
        batch.setColor(1.0f, 1.0f - pulse * 0.2f, pulse, 1.0f); 

        // Thêm hiệu ứng nhún nhảy để nổi bật
        float offsetY = MathUtils.sin(stateTimer * 15f) * 8f;
        batch.draw(currentTexture, x, y + Math.max(0, offsetY), width, height);
        batch.setColor(Color.WHITE);
    }

    /** Vẽ chữ "CON TIN" nhỏ phía trên đầu */
    public void drawLabel(ShapeRenderer sr) {
        if (!alive || !isVisible) return;
        // Vẽ hình chữ nhật nhỏ màu xanh làm label nền
        sr.setColor(0f, 0.6f, 1f, 0.75f);
        sr.rect(x + 5f, y + height + 4f, width - 10f, 8f);
    }

    /**
     * Kiểm tra xem đạn có bắn trúng con tin không.
     * @return true nếu bị bắn trúng (người chơi bị trừ HP)
     */
    public boolean isHit(float bulletX, float bulletY) {
        if (!alive || !isVisible) return false;
        return bounds.contains(bulletX, bulletY);
    }

    public boolean isAlive()     { return alive; }
    public boolean isVisible()   { return isVisible; }
    public Rectangle getBounds() { return bounds; }
    public float getX()          { return x; }
    public float getY()          { return y; }
    public float getWidth()      { return width; }
    public float getHeight()     { return height; }

    public void dispose() {
        if (textureRight != null) textureRight.dispose();
        if (textureLeft  != null) textureLeft.dispose();
    }
}
