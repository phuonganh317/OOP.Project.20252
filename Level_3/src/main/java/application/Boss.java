package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

/**
 * Boss cuối – Level 3: Đường Phố Đông Đúc
 * Máu nhiều, kích thước lớn, tốc độ thay đổi liên tục.
 */
public class Boss {

    private Texture textureRight;
    private Texture textureLeft;
    private Texture currentTexture;

    private float x, y;
    private float speed;
    private int   direction = 1;
    private boolean alive   = true;

    private float width  = 180f;
    private float height = 200f;

    private final Rectangle bounds;

    private static final float LEFT_BOUND  = 20f;
    private static final float RIGHT_BOUND = 760f;

    // Boss: 30 HP – cần nhiều đạn
    private float maxHp = 30f;
    private float hp    = 30f;

    // Thời gian để Boss tăng tốc ngẫu nhiên
    private float speedChangeTimer = 0f;
    private static final float SPEED_CHANGE_INTERVAL = 2.0f;

    public Boss(float startX, float startY) {
        this.x = startX;
        this.y = startY;
        this.speed = 80f;
        this.direction = 1;

        // Tái sử dụng texture đông-nam / tây-nam của Level 1 cho Boss
        textureRight = new Texture(Gdx.files.internal("boss_east.png"));
        textureLeft  = new Texture(Gdx.files.internal("boss_west.png"));
        currentTexture = textureRight;

        this.bounds = new Rectangle(x, y, width, height);
    }

    public void update(float deltaTime) {
        if (!alive) return;

        // Thay đổi tốc độ ngẫu nhiên định kỳ → Boss di chuyển khó đoán
        speedChangeTimer += deltaTime;
        if (speedChangeTimer >= SPEED_CHANGE_INTERVAL) {
            speed = MathUtils.random(60f, 150f);
            speedChangeTimer = 0f;
        }

        x += speed * direction * deltaTime;
        if (x + width >= RIGHT_BOUND) { x = RIGHT_BOUND - width; direction = -1; }
        else if (x <= LEFT_BOUND)     { x = LEFT_BOUND;          direction =  1; }

        bounds.setPosition(x, y);
        currentTexture = (direction == 1) ? textureRight : textureLeft;
    }

    public void draw(SpriteBatch batch) {
        if (!alive) return;
        batch.draw(currentTexture, x, y, width, height);
    }

    public void drawHpBar(ShapeRenderer sr) {
        if (!alive) return;
        // Boss có thanh máu rộng bên trên đầu + tên "BOSS"
        float barW = width;
        float barH = 10f;
        float barX = x;
        float barY = y + height + 6f;

        sr.setColor(Color.DARK_GRAY);
        sr.rect(barX - 2, barY - 2, barW + 4, barH + 4);
        sr.setColor(Color.RED);
        sr.rect(barX, barY, barW, barH);
        sr.setColor(Color.PURPLE);
        sr.rect(barX, barY, barW * (hp / maxHp), barH);
    }

    public boolean hit(float bulletX, float bulletY) {
        if (!alive) return false;
        if (bounds.contains(bulletX, bulletY)) {
            hp -= 1f;
            if (hp <= 0) alive = false;
            return true;
        }
        return false;
    }

    public boolean isAlive()     { return alive; }
    public Rectangle getBounds() { return bounds; }
    public float getHpRatio()    { return hp / maxHp; }

    public void dispose() {
        if (textureRight != null) textureRight.dispose();
        if (textureLeft  != null) textureLeft.dispose();
    }
}
