package application;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

/**
 * Quái thường – Level 3: Đường Phố Đông Đúc
 * Nhanh hơn và máu nhiều hơn Level 1.
 */
public class Monster {
    private AnimatedEnemySprite sprite;

    protected float x, y;
    protected float speed;
    protected int direction = 1;
    protected boolean alive = true;

    protected float width  = 200f;
    protected float height = 220f;

    protected final Rectangle bounds;

    protected static final float LEFT_BOUND  = 30f;
    protected static final float RIGHT_BOUND = 930f;

    // Level 3: máu cao hơn Level 1 (3 → 5)
    protected float maxHp = 5f;
    protected float hp    = 5f;

    // Màu thanh máu – quái thường dùng màu xanh lá
    protected Color hpColor = Color.GREEN;

    public Monster(float startX, float startY) {
        this(startX, startY, 5f, 90f, 200f);
    }

    public Monster(float startX, float startY, float maxHp, float minSpeed, float maxSpeed) {
        this.x = startX;
        this.y = startY;

        this.maxHp = maxHp;
        this.hp = maxHp;

        this.speed = MathUtils.random(minSpeed, maxSpeed);
        this.direction = MathUtils.randomBoolean() ? 1 : -1;

        sprite = new AnimatedEnemySprite();

        this.bounds = new Rectangle(x, y, width, height);
    }

    public void update(float deltaTime) {
        if (!alive) return;
        sprite.update(deltaTime);
        x += speed * direction * deltaTime;
        if (x + width >= RIGHT_BOUND) { x = RIGHT_BOUND - width; direction = -1; }
        else if (x <= LEFT_BOUND)     { x = LEFT_BOUND;          direction =  1; }
        bounds.setPosition(x, y);
    }

    public void draw(SpriteBatch batch) {
        if (!alive) return;
        sprite.draw(batch, x, y, width, height, direction);
    }

    public void drawHpBar(ShapeRenderer sr) {
        if (!alive) return;
        float barW = width;
        float barH = 6f;
        float barX = x;
        float barY = y + height + 4f;

        sr.setColor(Color.RED);
        sr.rect(barX, barY, barW, barH);
        sr.setColor(hpColor);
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

    public boolean isAlive()      { return alive; }
    public Rectangle getBounds()  { return bounds; }
    public float getCenterX()     { return x + width / 2f; }
    public float getCenterY()     { return y + height / 2f; }

    public void dispose() {
        if (sprite != null) sprite.dispose();
    }
}
