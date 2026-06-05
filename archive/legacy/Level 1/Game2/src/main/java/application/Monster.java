package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils; // Thêm import này
import com.badlogic.gdx.math.Rectangle;

public class Monster {
    private Texture textureRight;
    private Texture textureLeft;
    private Texture currentTexture;

    private float x, y;
    private float speed;
    private int direction = 1;
    private boolean alive = true;

    private float width  = 100f;
    private float height = 110f;

    private final Rectangle bounds;

    private static final float LEFT_BOUND  = 30f;
    private static final float RIGHT_BOUND = 830f;

    // HP
    private float maxHp = 3f;
    private float hp    = 3f;

    // SỬA: Bỏ tham số speedPx truyền vào, cho tự random trong Constructor
    public Monster(float startX, float startY) {
        this.x = startX;
        this.y = startY;

        // RANDOM TỐC ĐỘ: Ngẫu nhiên từ 60 (chậm) đến 160 (nhanh) pixel/giây
        this.speed = MathUtils.random(60f, 160f);

        // Ngẫu nhiên hướng đi ban đầu (lúc qua trái, lúc qua phải)
        this.direction = MathUtils.randomBoolean() ? 1 : -1;

        textureRight = new Texture(Gdx.files.internal("south-east.png"));
        textureLeft  = new Texture(Gdx.files.internal("south-west.png"));
        currentTexture = (direction == 1) ? textureRight : textureLeft;

        this.bounds = new Rectangle(x, y, width, height);
    }

    public void update(float deltaTime) {
        if (!alive) return;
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
        float barW = width;
        float barH = 6f;
        float barX = x;
        float barY = y + height + 4f;

        sr.setColor(Color.RED);
        sr.rect(barX, barY, barW, barH);
        sr.setColor(Color.GREEN);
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

    public boolean isAlive() { return alive; }

    public Rectangle getBounds() {
        return bounds;
    }

    public float getCenterX() { return x + width / 2f; }
    public float getCenterY() { return y + height / 2f; }

    public void dispose() {
        if (textureRight != null) textureRight.dispose();
        if (textureLeft  != null) textureLeft.dispose();
    }
}