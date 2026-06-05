package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.audio.Sound;

import net.mgsx.gltf.loaders.gltf.GLTFLoader;
import net.mgsx.gltf.scene3d.scene.Scene;
import net.mgsx.gltf.scene3d.scene.SceneAsset;
import net.mgsx.gltf.scene3d.scene.SceneManager;

public class Level1Screen implements Screen {

    private ShadowShooterGame game;
    private SpriteBatch   spriteBatch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont    font;
    private GlyphLayout   glyphLayout;

    private Texture backgroundTexture;

    private ForegroundElement fgWall;
    private ForegroundElement fgBoxes;
    private ForegroundElement fgWheels;

    private Array<Monster> monstersBack;  
    private Array<Monster> monstersMid;   
    private Array<Monster> monstersFront; 

    private int totalMonsters;
    private int aliveMonsters;

    private static final Rectangle OBS_BOX_LEFT  = new Rectangle(260f, 142f, 130f, 150f);
    private static final Rectangle OBS_BOXES_MID = new Rectangle(390f, 142f, 245f, 170f);
    private static final Rectangle OBS_WHEELS    = new Rectangle(680f, 130f, 215f, 135f);
    private static final Rectangle OBS_HYDRANT   = new Rectangle(366f, 126f, 65f, 95f);
    private static final float WALL_COLLISION_HEIGHT = 230f;

    private SceneManager      sceneManager;
    private PerspectiveCamera camera3D;
    private SceneAsset        gunAsset;
    private Scene             gunScene;
    private com.badlogic.gdx.graphics.g3d.environment.DirectionalLight light;
    private Vector3 gunPosition3D   = new Vector3();
    private Vector3 gunFacingDir    = new Vector3();
    private Vector3 targetPointer3D = new Vector3();
    private Vector3 tempVec         = new Vector3();

    private Viewport viewport;
    private float aimX, aimY;

    private int playerHp    = 100;
    private int maxPlayerHp = 100;
    
    private int ammo        = 35;
    private int maxAmmo     = 35;
    private int level       = 1;

    private static final float WAVE_TIME_SEC = 60f;
    private float waveTimer = WAVE_TIME_SEC;
    
    private Sound shootSound;

    private static final int W = 960;
    private static final int H = 540;

    public Level1Screen(ShadowShooterGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        spriteBatch   = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font          = new BitmapFont();
        font.getData().setScale(1.4f);
        glyphLayout   = new GlyphLayout();

        viewport = new FitViewport(W, H);

        backgroundTexture = new Texture(Gdx.files.internal("City1.png"));

        fgWall   = new ForegroundElement("wall1_crop.png",   0f,   0f, 960f, 456f);
        fgBoxes  = new ForegroundElement("boxes_crop.png",   0f, 142f, 960f, 294f);
        fgWheels = new ForegroundElement("wheels_crop.png", 354f, 102f, 536f, 192f);

        monstersBack = new Array<>();
        monstersBack.add(new Monster( 50f, 240f, 3f, 40f, 100f));
        monstersBack.add(new Monster(300f, 240f, 3f, 40f, 100f));
        monstersBack.add(new Monster(650f, 240f, 3f, 40f, 100f));

        monstersMid = new Array<>();
        monstersMid.add(new Monster(100f, 195f, 3f, 40f, 100f));
        monstersMid.add(new Monster(280f, 195f, 3f, 40f, 100f)); 
        monstersMid.add(new Monster(430f, 195f, 3f, 40f, 100f));
        monstersMid.add(new Monster(700f, 195f, 3f, 40f, 100f));

        monstersFront = new Array<>();
        monstersFront.add(new Monster(160f, 90f, 3f, 40f, 100f));
        monstersFront.add(new Monster(480f, 90f, 3f, 40f, 100f));
        monstersFront.add(new Monster(740f, 90f, 3f, 40f, 100f));

        totalMonsters = monstersBack.size + monstersMid.size + monstersFront.size;
        aliveMonsters = totalMonsters;

        sceneManager = new SceneManager();
        camera3D = new PerspectiveCamera(60, W, H);
        camera3D.position.set(0f, 0f, 8f);
        camera3D.lookAt(0, 0, 0);
        camera3D.near = 0.1f;
        camera3D.far  = 100f;
        camera3D.update();
        sceneManager.setCamera(camera3D);

        light = new com.badlogic.gdx.graphics.g3d.environment.DirectionalLight();
        light.set(Color.WHITE, new Vector3(0.3f, -1f, -0.3f).nor());
        sceneManager.environment.add(light);

        try {
            gunAsset = new GLTFLoader().load(Gdx.files.internal("gun.gltf"));
            gunScene = new Scene(gunAsset.scene);
            gunPosition3D.set(0f, -1.0f, 6.8f);
            sceneManager.addScene(gunScene);
        } catch (Exception e) {
            System.err.println("Lỗi load súng: " + e.getMessage());
        }
        
        try {
            shootSound = Gdx.audio.newSound(Gdx.files.internal("sounds/shoot.mp3"));
        } catch (Exception e) {}
    }

    @Override
    public void render(float dt) {
        ScreenUtils.clear(0, 0, 0, 1, true);

        tempVec.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(tempVec); 
        aimX = tempVec.x;
        aimY = tempVec.y;

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            handleShoot();
        }

        aliveMonsters = 0;
        for (Monster m : monstersBack)  { m.update(dt); if (m.isAlive()) aliveMonsters++; }
        for (Monster m : monstersMid)   { m.update(dt); if (m.isAlive()) aliveMonsters++; }
        for (Monster m : monstersFront) { m.update(dt); if (m.isAlive()) aliveMonsters++; }
        waveTimer = Math.max(0f, waveTimer - dt);

        // Check Win/Loss conditions
        if (aliveMonsters == 0) {
            game.completeLevel(1);
            return;
        }
        if (playerHp <= 0 || waveTimer <= 0f || (ammo <= 0 && aliveMonsters > 0)) {
            game.gameOver(1);
            return;
        }

        if (gunScene != null) {
            float mx = Gdx.input.getX();
            float my = Gdx.input.getY(); 

            Ray r = camera3D.getPickRay(mx, my);
            targetPointer3D.set(r.origin).add(tempVec.set(r.direction).scl(10f));
            gunFacingDir.set(targetPointer3D).sub(gunPosition3D).nor();

            float angleY = MathUtils.atan2(gunFacingDir.x, gunFacingDir.z) * MathUtils.radiansToDegrees;
            float angleX = MathUtils.atan2(gunFacingDir.y,
                    Vector2.len(gunFacingDir.x, gunFacingDir.z)) * MathUtils.radiansToDegrees;

            gunScene.modelInstance.transform.idt();
            gunScene.modelInstance.transform.setToTranslation(gunPosition3D);
            gunScene.modelInstance.transform.rotate(Vector3.Y, 180f);
            gunScene.modelInstance.transform.rotate(Vector3.Y, angleY);
            gunScene.modelInstance.transform.rotate(Vector3.X, angleX);
            gunScene.modelInstance.transform.scale(0.003f, 0.003f, 0.003f);
        }
        sceneManager.update(dt);

        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);
        spriteBatch.begin();
        spriteBatch.draw(backgroundTexture, 0, 0, W, H);        
        for (Monster m : monstersBack)  m.draw(spriteBatch);    
        fgWall.draw(spriteBatch);                                
        for (Monster m : monstersMid)   m.draw(spriteBatch);    
        fgBoxes.draw(spriteBatch);                               
        fgWheels.draw(spriteBatch);                              
        for (Monster m : monstersFront) m.draw(spriteBatch);    
        spriteBatch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (Monster m : monstersBack)  m.drawHpBar(shapeRenderer);
        for (Monster m : monstersMid)   m.drawHpBar(shapeRenderer);
        for (Monster m : monstersFront) m.drawHpBar(shapeRenderer);

        shapeRenderer.setColor(0.25f, 0.25f, 0.25f, 0.85f);
        shapeRenderer.rect(14f, 14f, 180f, 14f);
        float hpR = (float) playerHp / maxPlayerHp;
        shapeRenderer.setColor(hpR > 0.5f ? Color.GREEN : hpR > 0.25f ? Color.YELLOW : Color.RED);
        shapeRenderer.rect(14f, 14f, 180f * hpR, 14f);

        shapeRenderer.setColor(0.25f, 0.25f, 0.25f, 0.85f);
        shapeRenderer.rect(W - 134f, 32f, 120f, 8f);
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(W - 134f, 32f, 120f * ((float) ammo / maxAmmo), 8f);

        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 0.8f);
        shapeRenderer.rect(W / 2f - 100f, H - 20f, 200f, 8f);
        float tR = waveTimer / WAVE_TIME_SEC;
        shapeRenderer.setColor(tR > 0.3f ? Color.CYAN : Color.RED);
        shapeRenderer.rect(W / 2f - 100f, H - 20f, 200f * tR, 8f);

        shapeRenderer.setColor(1f, 0.1f, 0.1f, 0.95f);
        shapeRenderer.rect(aimX - 8f, aimY - 1.5f, 16f, 3f);
        shapeRenderer.rect(aimX - 1.5f, aimY - 8f, 3f, 16f);
        shapeRenderer.end();

        spriteBatch.begin();
        font.setColor(Color.WHITE);
        font.draw(spriteBatch, aliveMonsters + "/" + totalMonsters, 14f, H - 14f);
        String lvl = "Level " + level;
        glyphLayout.setText(font, lvl);
        font.draw(spriteBatch, lvl, W - glyphLayout.width - 14f, H - 14f);
        String tmr = (int) waveTimer + "s";
        glyphLayout.setText(font, tmr);
        font.draw(spriteBatch, tmr, W / 2f - glyphLayout.width / 2f, H - 14f);
        font.draw(spriteBatch, "HP: " + playerHp, 14f, 46f);
        String ammoStr = ammo + "/" + maxAmmo;
        glyphLayout.setText(font, ammoStr);
        font.draw(spriteBatch, ammoStr, W - glyphLayout.width - 14f, 28f);
        spriteBatch.end();

        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glViewport(viewport.getScreenX(), viewport.getScreenY(), viewport.getScreenWidth(), viewport.getScreenHeight());
        sceneManager.render();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        camera3D.viewportWidth = width;
        camera3D.viewportHeight = height;
        camera3D.update();
    }

    private void handleShoot() {
        if (ammo <= 0) return;
        ammo--;

        if (shootSound != null) {
            shootSound.play(); 
        }
        
        for (Monster m : monstersFront) {
            if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                m.hit(aimX, aimY);
                return; 
            }
        }

        boolean blockedByMidObstacles = OBS_BOX_LEFT.contains(aimX, aimY)
                                     || OBS_BOXES_MID.contains(aimX, aimY) 
                                     || OBS_WHEELS.contains(aimX, aimY) 
                                     || OBS_HYDRANT.contains(aimX, aimY);

        if (!blockedByMidObstacles) { 
            for (Monster m : monstersMid) {
                if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                    m.hit(aimX, aimY);
                    return; 
                }
            }
        }

        boolean blockedByWall = (aimY < WALL_COLLISION_HEIGHT);

        if (!blockedByWall) { 
            for (Monster m : monstersBack) {
                if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                    m.hit(aimX, aimY);
                    return;
                }
            }
        }
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        spriteBatch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        backgroundTexture.dispose();
        sceneManager.dispose();
        if (fgWall   != null) fgWall.dispose();
        if (fgBoxes  != null) fgBoxes.dispose();
        if (fgWheels != null) fgWheels.dispose();
        if (monstersBack  != null) for (Monster m : monstersBack)  m.dispose();
        if (monstersMid   != null) for (Monster m : monstersMid)   m.dispose();
        if (monstersFront != null) for (Monster m : monstersFront) m.dispose();
        if (gunAsset != null) gunAsset.dispose();
        if (shootSound != null) shootSound.dispose();
    }
}
