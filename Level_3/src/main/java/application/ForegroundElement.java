package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class ForegroundElement {
    private Texture texture;
    private float x, y, width, height;

    public ForegroundElement(String texturePath, float x, float y, float width, float height) {
        this.texture = new Texture(Gdx.files.internal(texturePath));
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void draw(SpriteBatch batch) {
        batch.draw(texture, x, y, width, height);
    }
    
    public float getY() { return y; }

    public void dispose() {
        if (texture != null) texture.dispose();
    }
}
