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
    private Texture textureSlashRight;
    private Texture textureSlashLeft;
    private Texture currentTexture;

    private float x, y;
    private float speed;
    private int   direction = 1;
    private boolean alive   = true;
    private boolean isVisible = true;
    private float stateTimer = 4f;

    private float width  = 180f;
    private float height = 200f;

    private final Rectangle bounds;

    private static final float LEFT_BOUND  = 20f;
    private static final float RIGHT_BOUND = 760f;

    // Boss: 50 HP (cần 50 viên đạn)
    private float maxHp = 50f;
    private float hp    = 50f;

    // Thời gian tấn công người chơi
    private float attackTimer = 0f;
    private static final float ATTACK_INTERVAL = 3.0f;
    private boolean attackReady = false;
    private float attackAnimTimer = 0f;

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
        textureSlashRight = new Texture(Gdx.files.internal("boss_slash_east.png"));
        textureSlashLeft  = new Texture(Gdx.files.internal("boss_slash_west.png"));
        currentTexture = textureRight;

        this.bounds = new Rectangle(x, y, width, height);
    }

    public void update(float deltaTime) {
        if (!alive) return;

        stateTimer -= deltaTime;
        if (stateTimer <= 0) {
            isVisible = !isVisible;
            if (isVisible) {
                stateTimer = MathUtils.random(3.0f, 5.0f);
            } else {
                // Di chuyển đến vị trí mới ngay lập tức khi tàng hình để hố đen làm cảnh báo
                x = MathUtils.random(LEFT_BOUND, RIGHT_BOUND - width);
                float[] lanes = {30f, 130f, 220f};
                y = lanes[MathUtils.random(0, 2)];
                stateTimer = MathUtils.random(1.5f, 2.5f);
            }
        }

        if (isVisible) {
            speedChangeTimer += deltaTime;
            if (speedChangeTimer >= SPEED_CHANGE_INTERVAL) {
                speed = MathUtils.random(60f, 150f);
                speedChangeTimer = 0f;
            }

            attackTimer += deltaTime;
            if (attackTimer >= ATTACK_INTERVAL) {
                attackReady = true;
                attackTimer = 0f;
            }

            x += speed * direction * deltaTime;
            if (x + width >= RIGHT_BOUND) { x = RIGHT_BOUND - width; direction = -1; }
            else if (x <= LEFT_BOUND)     { x = LEFT_BOUND;          direction =  1; }
        }
        
        if (attackAnimTimer > 0) {
            attackAnimTimer -= deltaTime;
        }

        bounds.setPosition(x, y);
        currentTexture = (direction == 1) ? textureRight : textureLeft;
    }

    public void draw(SpriteBatch batch) {
        if (!alive || !isVisible) return;
        
        if (attackAnimTimer > 0) {
            float p = 1f - (attackAnimTimer / 0.3f);
            float swing = MathUtils.sin(p * MathUtils.PI); 
            
            float offsetX = swing * direction * 100f;
            float offsetY = swing * 30f;
            
            Texture slashTex = (direction == 1) ? textureSlashRight : textureSlashLeft;
            
            batch.setColor(1f, 0.4f, 0.4f, 1f); 
            batch.draw(slashTex, 
                       x + offsetX, y + offsetY, 
                       width / 2f, height / 2f,  
                       width, height,            
                       1f, 1f,             
                       0f,                 
                       0, 0, slashTex.getWidth(), slashTex.getHeight(), 
                       false, false);
            batch.setColor(Color.WHITE);
        } else {
            batch.draw(currentTexture, x, y, width, height);
        }
    }

    public void drawHpBar(ShapeRenderer sr) {
        if (!alive) return;
        
        if (!isVisible) {
            float radius = 40f + 15f * MathUtils.sin(stateTimer * 15f);
            sr.setColor(0.2f, 0f, 0.4f, 0.9f);
            sr.circle(x + width / 2f, y + height / 2f, radius + 8f);
            sr.setColor(Color.BLACK);
            sr.circle(x + width / 2f, y + height / 2f, radius);
            return;
        }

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

    public boolean consumeAttack() {
        if (attackReady && alive) {
            attackReady = false;
            attackAnimTimer = 0.3f;
            return true;
        }
        return false;
    }

    public boolean hit(float bulletX, float bulletY) {
        if (!alive || !isVisible) return false;
        if (bounds.contains(bulletX, bulletY)) {
            hp -= 1f;
            if (hp <= 0) alive = false;
            return true;
        }
        return false;
    }

    public boolean isAlive()     { return alive; }
    public float getY()          { return y; }
    public Rectangle getBounds() { return bounds; }
    public float getHpRatio()    { return hp / maxHp; }

    public void dispose() {
        if (textureRight != null) textureRight.dispose();
        if (textureLeft  != null) textureLeft.dispose();
        if (textureSlashRight != null) textureSlashRight.dispose();
        if (textureSlashLeft  != null) textureSlashLeft.dispose();
    }
}
