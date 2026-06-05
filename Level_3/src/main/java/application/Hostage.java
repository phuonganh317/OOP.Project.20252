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

    private Texture texture;
    
    private float x, y;
    private float speed;
    private int   direction = 1;
    private boolean alive   = true;

    private float width  = 80f;
    private float height = 100f;

    private final Rectangle bounds;

    private static final float LEFT_BOUND  = 30f;
    private static final float RIGHT_BOUND = 830f;

    public Hostage(float startX, float startY) {
        this.x = startX;
        this.y = startY;
        // Con tin di chuyển chậm hơn quái
        this.speed     = MathUtils.random(40f, 80f);
        this.direction = MathUtils.randomBoolean() ? 1 : -1;

        texture = new Texture(Gdx.files.internal("hostage.png"));
        
        this.bounds = new Rectangle(x, y, width, height);
    }

    public void update(float deltaTime) {
        if (!alive) return;
        x += speed * direction * deltaTime;
        if (x + width >= RIGHT_BOUND) { x = RIGHT_BOUND - width; direction = -1; }
        else if (x <= LEFT_BOUND)     { x = LEFT_BOUND;          direction =  1; }
        bounds.setPosition(x, y);
    }

    public void draw(SpriteBatch batch) {
        if (!alive) return;
        // Vẽ con tin với màu hơi xanh để phân biệt với quái
        batch.setColor(0.6f, 0.9f, 1.0f, 1.0f);
        batch.draw(texture, x, y, width, height);
        batch.setColor(Color.WHITE);
    }

    /** Vẽ chữ "CON TIN" nhỏ phía trên đầu */
    public void drawLabel(ShapeRenderer sr) {
        if (!alive) return;
        // Vẽ hình chữ nhật nhỏ màu xanh làm label nền
        sr.setColor(0f, 0.6f, 1f, 0.75f);
        sr.rect(x + 5f, y + height + 4f, width - 10f, 8f);
    }

    /**
     * Kiểm tra xem đạn có bắn trúng con tin không.
     * @return true nếu bị bắn trúng (người chơi bị trừ HP)
     */
    public boolean isHit(float bulletX, float bulletY) {
        if (!alive) return false;
        return bounds.contains(bulletX, bulletY);
    }

    public boolean isAlive()     { return alive; }
    public Rectangle getBounds() { return bounds; }

    public void dispose() {
        if (texture != null) texture.dispose();
    }
}
