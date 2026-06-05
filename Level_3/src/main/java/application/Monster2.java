package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

/**
 * Monster2 – Kẻ địch Level 2.
 * Cấu trúc copy y chang Monster.java (Level 1).
 * Thêm enum Type để phân loại 4 loại quái.
 */
public class Monster2 {

    public enum Type { NORMAL, SPLIT, BOSS, HOSTAGE }

    // ── Texture (dùng lại asset Level 1) ─────────────────────
    private Texture textureRight;
    private Texture textureLeft;
    private Texture currentTexture;
    private AnimatedEnemySprite animatedSprite;

    // ── Vị trí & chuyển động – COPY Monster.java ─────────────
    private float x, y;
    private float speed;
    private float baseSpeed;
    private int   direction = 1;
    private boolean alive   = true;

    private float width, height;

    // ── Hitbox – COPY Monster.java ────────────────────────────
    private final Rectangle bounds;

    // ── Biên – COPY NGUYÊN từ Monster.java ───────────────────
    private static final float LEFT_BOUND  = 30f;
    private static final float RIGHT_BOUND = 930f;

    // ── HP – COPY Monster.java ────────────────────────────────
    private float maxHp;
    private float hp;

    private final Type type;

    // ─────────────────────────────────────────────────────────
    //  Constructor – cấu trúc giống Monster(float, float)
    // ─────────────────────────────────────────────────────────
    public Monster2(float startX, float startY, Type type) {
        this.x    = startX;
        this.y    = startY;
        this.type = type;

        switch (type) {
            case BOSS:
                maxHp  = 5f;
                width  = 130f; height = 140f;
                speed  = MathUtils.random(50f, 80f);
                // Dùng lại east.png / west.png đã có
                textureRight = new Texture(Gdx.files.internal("east.png"));
                textureLeft  = new Texture(Gdx.files.internal("west.png"));
                break;

            case SPLIT:
                maxHp  = 1f;
                width  = 90f; height = 100f;
                speed  = MathUtils.random(90f, 180f);
                // Dùng lại north-east.png / north-west.png đã có
                textureRight = new Texture(Gdx.files.internal("north-east.png"));
                textureLeft  = new Texture(Gdx.files.internal("north-west.png"));
                break;

            case HOSTAGE:
                maxHp  = 999f;
                width  = 80f; height = 100f;
                speed  = MathUtils.random(40f, 65f);
                // Dùng lại north.png / south.png đã có
                textureRight = new Texture(Gdx.files.internal("north.png"));
                textureLeft  = new Texture(Gdx.files.internal("south.png"));
                break;

            default: // NORMAL – giống hệt Monster.java
                maxHp  = 3f;
                width  = 200f; height = 220f;
                speed  = MathUtils.random(60f, 160f);
                animatedSprite = new AnimatedEnemySprite();
                break;
        }

        hp        = maxHp;
        baseSpeed = speed;
        // Random hướng đầu – COPY Monster.java
        this.direction = MathUtils.randomBoolean() ? 1 : -1;
        if (animatedSprite == null) {
            currentTexture = (direction == 1) ? textureRight : textureLeft;
        }
        this.bounds    = new Rectangle(x, y, width, height);
    }

    // ─────────────────────────────────────────────────────────
    //  update() – COPY NGUYÊN Monster.java, thêm enrage boss
    // ─────────────────────────────────────────────────────────
    public void update(float deltaTime) {
        if (!alive) return;
        if (animatedSprite != null) {
            animatedSprite.update(deltaTime);
        }

        // Boss enrage khi HP ≤ 50% (tính năng mới Level 2)
        if (type == Type.BOSS && hp <= maxHp * 0.5f) {
            speed = baseSpeed * 1.8f;
        }

        x += speed * direction * deltaTime;
        if (x + width >= RIGHT_BOUND) { x = RIGHT_BOUND - width; direction = -1; }
        else if (x <= LEFT_BOUND)     { x = LEFT_BOUND;          direction =  1; }

        bounds.setPosition(x, y);
        if (animatedSprite == null) {
            currentTexture = (direction == 1) ? textureRight : textureLeft;
        }
    }

    // ─────────────────────────────────────────────────────────
    //  draw() – COPY NGUYÊN Monster.java
    // ─────────────────────────────────────────────────────────
    public void draw(SpriteBatch batch) {
        if (!alive) return;
        if (animatedSprite != null) {
            animatedSprite.draw(batch, x, y, width, height, direction);
        } else {
            batch.draw(currentTexture, x, y, width, height);
        }
    }

    // ─────────────────────────────────────────────────────────
    //  drawHpBar() – COPY Monster.java, boss dùng màu cam
    // ─────────────────────────────────────────────────────────
    public void drawHpBar(ShapeRenderer sr) {
        if (!alive) return;
        float barW = width;
        float barH = 6f;
        float barX = x;
        float barY = y + height + 4f;

        sr.setColor(Color.RED);
        sr.rect(barX, barY, barW, barH);
        // Boss dùng cam, còn lại dùng xanh (COPY Monster.java)
        sr.setColor(type == Type.BOSS ? Color.ORANGE : Color.GREEN);
        sr.rect(barX, barY, barW * (hp / maxHp), barH);
    }

    // ─────────────────────────────────────────────────────────
    //  hit() – mở rộng Monster.hit(), trả về enum HitResult
    // ─────────────────────────────────────────────────────────
    public enum HitResult { MISS, DAMAGED, KILLED, HOSTAGE_HIT }

    public HitResult hit(float bulletX, float bulletY) {
        if (!alive || !bounds.contains(bulletX, bulletY)) return HitResult.MISS;
        if (type == Type.HOSTAGE) {
            alive = false;
            return HitResult.HOSTAGE_HIT;
        }
        hp -= 1f;
        if (hp <= 0f) { alive = false; return HitResult.KILLED; }
        return HitResult.DAMAGED;
    }

    // ─────────────────────────────────────────────────────────
    //  Getters – COPY Monster.java
    // ─────────────────────────────────────────────────────────
    public boolean   isAlive()    { return alive;  }
    public Rectangle getBounds()  { return bounds; }
    public Type      getType()    { return type;   }
    public float     getX()       { return x;      }
    public float     getY()       { return y;      }
    public float     getWidth()   { return width;  }
    public float     getCenterX() { return x + width  / 2f; }
    public float     getCenterY() { return y + height / 2f; }

    // ─────────────────────────────────────────────────────────
    //  dispose() – COPY NGUYÊN Monster.java
    // ─────────────────────────────────────────────────────────
    public void dispose() {
        if (textureRight != null) textureRight.dispose();
        if (textureLeft  != null) textureLeft.dispose();
        if (animatedSprite != null) animatedSprite.dispose();
    }
}
