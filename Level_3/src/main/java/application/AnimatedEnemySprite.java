package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

public class AnimatedEnemySprite {
    private static final int FRAME_COUNT = 8;
    private static final int FRAME_WIDTH = 128;
    private static final int FRAME_HEIGHT = 128;
    private static final float FRAME_DURATION = 0.10f;

    private final Texture rightTexture;
    private final Texture leftTexture;
    private final Animation<TextureRegion> rightAnimation;
    private final Animation<TextureRegion> leftAnimation;
    private float stateTime;

    public AnimatedEnemySprite() {
        rightTexture = new Texture(Gdx.files.internal(AssetPaths.ENEMY_RIGHT_SHEET));
        leftTexture = new Texture(Gdx.files.internal(AssetPaths.ENEMY_LEFT_SHEET));
        rightAnimation = buildAnimation(rightTexture);
        leftAnimation = buildAnimation(leftTexture);
    }

    public void update(float deltaTime) {
        stateTime += deltaTime;
    }

    public void draw(SpriteBatch batch, float x, float y, float width, float height, int direction) {
        Animation<TextureRegion> animation = direction >= 0 ? rightAnimation : leftAnimation;
        batch.draw(animation.getKeyFrame(stateTime), x, y, width, height);
    }

    public void dispose() {
        rightTexture.dispose();
        leftTexture.dispose();
    }

    private Animation<TextureRegion> buildAnimation(Texture texture) {
        Array<TextureRegion> frames = new Array<>();
        TextureRegion[][] splitFrames = TextureRegion.split(texture, FRAME_WIDTH, FRAME_HEIGHT);
        for (int i = 0; i < FRAME_COUNT; i++) {
            frames.add(splitFrames[0][i]);
        }

        Animation<TextureRegion> animation = new Animation<>(FRAME_DURATION, frames);
        animation.setPlayMode(Animation.PlayMode.LOOP);
        return animation;
    }
}
