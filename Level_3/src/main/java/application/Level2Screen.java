package application;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import net.mgsx.gltf.loaders.gltf.GLTFLoader;
import net.mgsx.gltf.scene3d.scene.Scene;
import net.mgsx.gltf.scene3d.scene.SceneAsset;
import net.mgsx.gltf.scene3d.scene.SceneManager;

public class Level2Screen implements Screen {

    private ShadowShooterGame game;
    private SpriteBatch   spriteBatch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont    font;
    private GlyphLayout   glyphLayout;

    private Texture backgroundTexture;          

    private Array<Monster2> monstersBack;
    private Array<Monster2> monstersMid;
    private Array<Monster2> monstersFront;
    private Array<Monster2> hostages;           
    private Array<AmmoDrop> ammoDrops;

    private int totalMonsters;
    private int aliveMonsters;

    private static final float WALL_COLLISION_HEIGHT = 360f;

    private static final float ROAD_Y_TOP    = 465f;
    private static final float ROAD_Y_UPPER  = 330f;
    private static final float ROAD_Y_MIDDLE = 205f;
    private static final float ROAD_Y_LOWER  = 80f;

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

    private int playerHp    = 5;
    private int maxPlayerHp = 5;
    private int ammo        = 35;
    private int maxAmmo     = 35;
    private int score       = 0;
    private int level       = 2;

    private int   currentWave      = 1;
    private static final int   TOTAL_WAVES   = 3;
    private static final float WAVE_TIME_SEC = 45f;
    private float waveTimer        = WAVE_TIME_SEC;
    private int ammoDropsRemaining = 0;
    private float ammoDropTimer = 0f;

    private enum State { PLAYING, WAVE_CLEAR }
    private State state    = State.PLAYING;
    private boolean shopDone = false;

    private Sound shootSound;

    private static final int W = 960;
    private static final int H = 720;

    public Level2Screen(ShadowShooterGame game) {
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

        backgroundTexture = new Texture(Gdx.files.internal(AssetPaths.BACKGROUND_LEVEL_2));

        spawnWave(1);

        sceneManager = new SceneManager();
        camera3D     = new PerspectiveCamera(60, W, H);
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
        } catch (Exception e) {}

        try {
            shootSound = Gdx.audio.newSound(Gdx.files.internal("sounds/shoot.mp3"));
        } catch (Exception e) {}
    }

    private void spawnWave(int wave) {
        disposeWave();

        monstersBack  = new Array<>();
        monstersMid   = new Array<>();
        monstersFront = new Array<>();
        hostages      = new Array<>();
        ammoDrops     = new Array<>();

        switch (wave) {
            case 1:
                monstersBack.add(new Monster2( 60f, ROAD_Y_TOP, Monster2.Type.NORMAL));
                monstersBack.add(new Monster2(330f, ROAD_Y_TOP, Monster2.Type.NORMAL));
                monstersBack.add(new Monster2(640f, ROAD_Y_TOP, Monster2.Type.NORMAL));

                monstersMid.add(new Monster2(100f, ROAD_Y_UPPER, Monster2.Type.NORMAL));
                monstersMid.add(new Monster2(290f, ROAD_Y_UPPER, Monster2.Type.SPLIT));
                monstersMid.add(new Monster2(450f, ROAD_Y_MIDDLE, Monster2.Type.NORMAL));
                monstersMid.add(new Monster2(680f, ROAD_Y_MIDDLE, Monster2.Type.NORMAL));

                monstersFront.add(new Monster2(150f, ROAD_Y_LOWER, Monster2.Type.NORMAL));
                monstersFront.add(new Monster2(420f, ROAD_Y_LOWER, Monster2.Type.NORMAL));
                monstersFront.add(new Monster2(690f, ROAD_Y_LOWER, Monster2.Type.NORMAL));
                break;
            case 2:
                monstersBack.add(new Monster2( 80f, ROAD_Y_TOP, Monster2.Type.NORMAL));
                monstersBack.add(new Monster2(360f, ROAD_Y_TOP, Monster2.Type.SPLIT));
                monstersBack.add(new Monster2(640f, ROAD_Y_TOP, Monster2.Type.NORMAL));

                monstersMid.add(new Monster2( 90f, ROAD_Y_UPPER, Monster2.Type.NORMAL));
                monstersMid.add(new Monster2(300f, ROAD_Y_UPPER, Monster2.Type.SPLIT));
                monstersMid.add(new Monster2(510f, ROAD_Y_MIDDLE, Monster2.Type.SPLIT));
                monstersMid.add(new Monster2(720f, ROAD_Y_MIDDLE, Monster2.Type.NORMAL));

                monstersFront.add(new Monster2(180f, ROAD_Y_LOWER, Monster2.Type.NORMAL));
                monstersFront.add(new Monster2(430f, ROAD_Y_LOWER, Monster2.Type.NORMAL));
                monstersFront.add(new Monster2(680f, ROAD_Y_LOWER, Monster2.Type.NORMAL));

                hostages.add(new Monster2(310f, ROAD_Y_LOWER, Monster2.Type.HOSTAGE));
                hostages.add(new Monster2(570f, ROAD_Y_MIDDLE, Monster2.Type.HOSTAGE));
                break;
            case 3:
                monstersBack.add(new Monster2(210f, ROAD_Y_TOP, Monster2.Type.BOSS));
                monstersBack.add(new Monster2(620f, ROAD_Y_TOP, Monster2.Type.NORMAL));

                monstersMid.add(new Monster2(110f, ROAD_Y_UPPER, Monster2.Type.NORMAL));
                monstersMid.add(new Monster2(440f, ROAD_Y_MIDDLE, Monster2.Type.SPLIT));
                monstersMid.add(new Monster2(700f, ROAD_Y_MIDDLE, Monster2.Type.NORMAL));

                monstersFront.add(new Monster2(150f, ROAD_Y_LOWER, Monster2.Type.NORMAL));
                monstersFront.add(new Monster2(450f, ROAD_Y_LOWER, Monster2.Type.NORMAL));
                monstersFront.add(new Monster2(710f, ROAD_Y_LOWER, Monster2.Type.NORMAL));

                hostages.add(new Monster2(280f, ROAD_Y_LOWER, Monster2.Type.HOSTAGE));
                hostages.add(new Monster2(550f, ROAD_Y_MIDDLE, Monster2.Type.HOSTAGE));
                hostages.add(new Monster2(390f, ROAD_Y_UPPER, Monster2.Type.HOSTAGE));
                break;
        }

        totalMonsters = monstersBack.size + monstersMid.size + monstersFront.size;
        aliveMonsters = totalMonsters;
        waveTimer     = WAVE_TIME_SEC;
        ammoDropsRemaining = wave + 1;
        ammoDropTimer = 6f;
        shopDone      = false;
        state         = State.PLAYING;
    }

    @Override
    public void render(float dt) {
        ScreenUtils.clear(0, 0, 0, 1, true);

        tempVec.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(tempVec);
        aimX = tempVec.x;
        aimY = tempVec.y;

        if (playerHp <= 0 || (ammo <= 0 && aliveMonsters > 0 && state == State.PLAYING)) {
            game.gameOver(2);
            return;
        }

        if (state == State.PLAYING) {
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                handleShoot();
            }

            aliveMonsters = 0;
            for (Monster2 m : monstersBack)  { m.update(dt); if (m.isAlive()) aliveMonsters++; }
            for (Monster2 m : monstersMid)   { m.update(dt); if (m.isAlive()) aliveMonsters++; }
            for (Monster2 m : monstersFront) { m.update(dt); if (m.isAlive()) aliveMonsters++; }
            for (Monster2 h : hostages)      { h.update(dt); }
            updateAmmoDrops(dt);

            waveTimer = Math.max(0f, waveTimer - dt);
            checkWaveOver();

        } else if (state == State.WAVE_CLEAR) {
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                if (!shopDone) {
                    ammo     = Math.min(ammo + 10, maxAmmo);
                    shopDone = true;
                } else {
                    currentWave++;
                    spawnWave(currentWave);
                }
            }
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
        for (Monster2 m : monstersBack) m.draw(spriteBatch);
        for (Monster2 m : monstersMid) m.draw(spriteBatch);
        for (Monster2 h : hostages) h.draw(spriteBatch);
        for (AmmoDrop drop : ammoDrops) drop.draw(spriteBatch);
        for (Monster2 m : monstersFront) m.draw(spriteBatch);
        spriteBatch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (Monster2 m : monstersBack)  m.drawHpBar(shapeRenderer);
        for (Monster2 m : monstersMid)   m.drawHpBar(shapeRenderer);
        for (Monster2 m : monstersFront) m.drawHpBar(shapeRenderer);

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
        shapeRenderer.rect(aimX - 8f,   aimY - 1.5f, 16f, 3f);
        shapeRenderer.rect(aimX - 1.5f, aimY - 8f,   3f,  16f);
        shapeRenderer.end();

        spriteBatch.begin();
        font.setColor(Color.WHITE);
        font.draw(spriteBatch, aliveMonsters + "/" + totalMonsters, 14f, H - 14f);

        String lvlStr = "Level " + level + "  Wave " + currentWave + "/" + TOTAL_WAVES;
        glyphLayout.setText(font, lvlStr);
        font.draw(spriteBatch, lvlStr, W - glyphLayout.width - 14f, H - 14f);

        font.draw(spriteBatch, "HP: " + playerHp, 14f, 46f);
        String ammoStr = ammo + "/" + maxAmmo;
        glyphLayout.setText(font, ammoStr);
        font.draw(spriteBatch, ammoStr, W - glyphLayout.width - 14f, 28f);

        String sc = "Score: " + score;
        glyphLayout.setText(font, sc);
        font.draw(spriteBatch, sc, W / 2f - glyphLayout.width / 2f, 28f);

        String tmr = (int) waveTimer + "s";
        glyphLayout.setText(font, tmr);
        font.draw(spriteBatch, tmr, W / 2f - glyphLayout.width / 2f, H - 14f);

        spriteBatch.end();

        if (state == State.WAVE_CLEAR) drawOverlay();

        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glViewport(viewport.getScreenX(), viewport.getScreenY(),
                viewport.getScreenWidth(), viewport.getScreenHeight());
        sceneManager.render();
    }

    private void handleShoot() {
        if (ammo <= 0) return;
        ammo--;

        if (shootSound != null) shootSound.play();

        for (AmmoDrop drop : ammoDrops) {
            if (drop.hit(aimX, aimY)) {
                ammo += 10;
                score += 5;
                return;
            }
        }

        for (Monster2 h : hostages) {
            if (h.isAlive() && h.getBounds().contains(aimX, aimY)) {
                Monster2.HitResult r = h.hit(aimX, aimY);
                if (r == Monster2.HitResult.HOSTAGE_HIT) {
                    playerHp = Math.max(0, playerHp - 1);
                }
                return;
            }
        }
        for (Monster2 m : monstersFront) {
            if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                processHit(m, monstersFront);
                return;
            }
        }

        for (Monster2 h : hostages) {
            if (h.isAlive() && h.getBounds().contains(aimX, aimY)) {
                Monster2.HitResult r = h.hit(aimX, aimY);
                if (r == Monster2.HitResult.HOSTAGE_HIT) {
                    playerHp = Math.max(0, playerHp - 1);
                }
                return;
            }
        }
        for (Monster2 m : monstersMid) {
            if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                processHit(m, monstersMid);
                return;
            }
        }

        boolean blockedByWall = (aimY < WALL_COLLISION_HEIGHT);

        if (!blockedByWall) {
            for (Monster2 m : monstersBack) {
                if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                    processHit(m, monstersBack);
                    return;
                }
            }
        }
    }

    private void processHit(Monster2 m, Array<Monster2> layer) {
        Monster2.HitResult r = m.hit(aimX, aimY);
        if (r == Monster2.HitResult.KILLED) {
            score += scoreOf(m.getType());
            if (m.getType() == Monster2.Type.SPLIT) spawnSplitChildren(m, layer);
        } else if (r == Monster2.HitResult.DAMAGED) {
            score += 2;
        }
    }

    private void updateAmmoDrops(float dt) {
        ammoDropTimer -= dt;
        if (ammoDropsRemaining > 0 && ammoDropTimer <= 0f) {
            float x = MathUtils.random(80f, W - 170f);
            int variant = (currentWave + ammoDropsRemaining) % 4;
            ammoDrops.add(new AmmoDrop(x, H + 20f, variant));
            ammoDropsRemaining--;
            ammoDropTimer = MathUtils.random(9f, 13f);
        }

        for (int i = ammoDrops.size - 1; i >= 0; i--) {
            AmmoDrop drop = ammoDrops.get(i);
            drop.update(dt);
            if (!drop.isActive()) {
                drop.dispose();
                ammoDrops.removeIndex(i);
            }
        }
    }

    private void spawnSplitChildren(Monster2 parent, Array<Monster2> layer) {
        float px = parent.getX(), py = parent.getY();
        layer.add(new Monster2(Math.max(30f,  px - 70f), py, Monster2.Type.NORMAL));
        layer.add(new Monster2(Math.min(730f, px + 70f), py, Monster2.Type.NORMAL));
        totalMonsters += 2;
    }

    private int scoreOf(Monster2.Type t) {
        switch (t) { case BOSS: return 50; case SPLIT: return 20; default: return 10; }
    }

    private void checkWaveOver() {
        boolean allDead = true;
        for (Monster2 m : monstersBack)  if (m.isAlive()) { allDead = false; break; }
        if (allDead) for (Monster2 m : monstersMid)   if (m.isAlive()) { allDead = false; break; }
        if (allDead) for (Monster2 m : monstersFront) if (m.isAlive()) { allDead = false; break; }

        if (!allDead && waveTimer > 0f) return;

        if (!allDead && waveTimer <= 0f) {
            game.gameOver(2);
            return;
        }

        if (currentWave >= TOTAL_WAVES) {
            game.completeLevel(2);
        } else {
            state = State.WAVE_CLEAR;
        }
    }

    private void drawOverlay() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.62f);
        shapeRenderer.rect(0, 0, W, H);
        shapeRenderer.end();

        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);
        spriteBatch.begin();

        font.getData().setScale(2.2f);
        font.setColor(Color.CYAN);
        centerText("WAVE " + currentWave + " CLEARED!", H / 2f + 90f);
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
        centerText("HP: " + playerHp + "   Ammo: " + ammo + "/" + maxAmmo, H / 2f + 30f);
        centerText("Score: " + score, H / 2f - 10f);
        font.setColor(shopDone ? Color.YELLOW : Color.GREEN);
        centerText(shopDone
                ? "[ Click ] Go to Wave " + (currentWave + 1)
                : "[ Click ] Get +10 ammo",
                H / 2f - 60f);

        font.getData().setScale(1.4f);
        spriteBatch.end();
    }

    private void centerText(String text, float y) {
        glyphLayout.setText(font, text);
        font.draw(spriteBatch, text, W / 2f - glyphLayout.width / 2f, y);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        camera3D.viewportWidth  = width;
        camera3D.viewportHeight = height;
        camera3D.update();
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
        if (backgroundTexture != null) backgroundTexture.dispose();
        sceneManager.dispose();
        if (gunAsset   != null) gunAsset.dispose();
        if (shootSound != null) shootSound.dispose();
        disposeWave();
    }

    private void disposeWave() {
        if (monstersBack  != null) for (Monster2 m : monstersBack)  m.dispose();
        if (monstersMid   != null) for (Monster2 m : monstersMid)   m.dispose();
        if (monstersFront != null) for (Monster2 m : monstersFront) m.dispose();
        if (hostages      != null) for (Monster2 h : hostages)      h.dispose();
        if (ammoDrops     != null) for (AmmoDrop drop : ammoDrops)  drop.dispose();
    }
}
