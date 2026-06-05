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

public class Level3Screen implements Screen {

    private ShadowShooterGame game;
    private SpriteBatch   spriteBatch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont    font;
    private BitmapFont    fontBig;
    private GlyphLayout   glyphLayout;

    private Texture backgroundTexture;

    private ForegroundElement fgWall;
    private ForegroundElement fgBoxes;
    private ForegroundElement fgWheels;

    private Array<Monster>      monstersBack;   
    private Array<Monster>      monstersMid;    
    private Array<Monster>      monstersFront;  

    private Array<SplitMonster> splitMonstersBack;
    private Array<SplitMonster> splitMonstersMid;

    private Array<Monster> spawnedChildren = new Array<>();

    private Boss boss;
    private boolean bossActive = false; 

    private Array<Hostage> hostages;

    private int totalMonsters;
    private int aliveMonsters;

    private static final Rectangle OBS_BOX_LEFT  = new Rectangle(260f, 142f, 130f, 150f);
    private static final Rectangle OBS_BOXES_MID = new Rectangle(390f, 142f, 245f, 170f);
    private static final Rectangle OBS_WHEELS    = new Rectangle(680f, 130f, 215f, 135f);
    private static final Rectangle OBS_HYDRANT   = new Rectangle(366f, 126f,  65f,  95f);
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

    private int ammo    = 300; 
    private int maxAmmo = 300;
    private int level   = 3;

    private int score = 0;

    private static final float WAVE_TIME_SEC = 120f;
    private float waveTimer = WAVE_TIME_SEC;

    private Sound shootSound;

    private static final int W = 960;
    private static final int H = 540;

    private float hitHostageTimer = 0f;

    public Level3Screen(ShadowShooterGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        spriteBatch   = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font          = new BitmapFont();
        font.getData().setScale(1.4f);
        fontBig = new BitmapFont();
        fontBig.getData().setScale(3.0f);
        glyphLayout = new GlyphLayout();

        viewport = new FitViewport(W, H);

        backgroundTexture = new Texture(Gdx.files.internal("City_ruin.png"));

        fgWall   = new ForegroundElement("wall1_crop.png",   0f,   0f, 960f, 456f);
        fgBoxes  = new ForegroundElement("boxes_crop.png",   0f, 142f, 960f, 294f);
        fgWheels = new ForegroundElement("wheels_crop.png", 354f, 102f, 536f, 192f);

        monstersBack = new Array<>();
        monstersBack.add(new Monster( 30f, 240f));
        monstersBack.add(new Monster(200f, 240f));
        monstersBack.add(new Monster(430f, 240f));
        monstersBack.add(new Monster(620f, 240f));

        monstersMid = new Array<>();
        monstersMid.add(new Monster( 60f, 195f));
        monstersMid.add(new Monster(220f, 195f));
        monstersMid.add(new Monster(390f, 195f));
        monstersMid.add(new Monster(570f, 195f));

        monstersFront = new Array<>();
        monstersFront.add(new Monster(100f, 90f));
        monstersFront.add(new Monster(320f, 90f));
        monstersFront.add(new Monster(550f, 90f));

        splitMonstersBack = new Array<>();
        splitMonstersBack.add(new SplitMonster(120f, 245f));
        splitMonstersBack.add(new SplitMonster(700f, 245f));

        splitMonstersMid = new Array<>();
        splitMonstersMid.add(new SplitMonster(160f, 200f));
        splitMonstersMid.add(new SplitMonster(600f, 200f));

        hostages = new Array<>();
        hostages.add(new Hostage(350f, 195f));
        hostages.add(new Hostage(500f,  90f));
        hostages.add(new Hostage(250f, 240f));

        boss = new Boss(450f, 255f);

        totalMonsters = monstersBack.size + monstersMid.size + monstersFront.size
                      + splitMonstersBack.size + splitMonstersMid.size;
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
        } catch (Exception e) {}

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
        for (Monster m : monstersBack)       { m.update(dt); if (m.isAlive()) aliveMonsters++; }
        for (Monster m : monstersMid)        { m.update(dt); if (m.isAlive()) aliveMonsters++; }
        for (Monster m : monstersFront)      { m.update(dt); if (m.isAlive()) aliveMonsters++; }
        for (SplitMonster sm : splitMonstersBack) {
            sm.update(dt);
            if (sm.isAlive()) aliveMonsters++;
            for (Monster child : sm.getSpawnedChildren()) {
                if (!spawnedChildren.contains(child, true)) {
                    spawnedChildren.add(child);
                    aliveMonsters++;
                }
            }
        }
        for (SplitMonster sm : splitMonstersMid) {
            sm.update(dt);
            if (sm.isAlive()) aliveMonsters++;
            for (Monster child : sm.getSpawnedChildren()) {
                if (!spawnedChildren.contains(child, true)) {
                    spawnedChildren.add(child);
                    aliveMonsters++;
                }
            }
        }
        for (Monster child : spawnedChildren) { child.update(dt); if (child.isAlive()) aliveMonsters++; }

        for (Hostage h : hostages) h.update(dt);

        if (!bossActive && aliveMonsters < 5) {
            bossActive = true;
            totalMonsters++; 
        }

        if (bossActive) boss.update(dt);

        if (hitHostageTimer > 0) hitHostageTimer -= dt;
        waveTimer = Math.max(0f, waveTimer - dt);

        boolean allNormalDead = (aliveMonsters == 0);
        boolean bossDead      = !boss.isAlive();
        
        if (bossActive && bossDead && allNormalDead) {
            game.completeLevel(3);
            return;
        }
        if (playerHp <= 0 || waveTimer <= 0f || (ammo <= 0 && (!allNormalDead || (bossActive && !bossDead)))) {
            game.gameOver(3);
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

        if (hitHostageTimer > 0) {
            spriteBatch.setColor(1f, 0.4f, 0.4f, 1f);
        }

        spriteBatch.draw(backgroundTexture, 0, 0, W, H);
        spriteBatch.setColor(Color.WHITE);

        if (bossActive) boss.draw(spriteBatch);
        for (Monster m : monstersBack)        m.draw(spriteBatch);
        for (SplitMonster sm : splitMonstersBack) sm.draw(spriteBatch);

        fgWall.draw(spriteBatch);

        for (Monster m : monstersMid)         m.draw(spriteBatch);
        for (SplitMonster sm : splitMonstersMid)  sm.draw(spriteBatch);

        fgBoxes.draw(spriteBatch);
        fgWheels.draw(spriteBatch);

        for (Monster m : monstersFront)       m.draw(spriteBatch);
        for (Monster child : spawnedChildren) child.draw(spriteBatch);
        for (Hostage h : hostages)            h.draw(spriteBatch);

        spriteBatch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (Monster m : monstersBack)            m.drawHpBar(shapeRenderer);
        for (Monster m : monstersMid)             m.drawHpBar(shapeRenderer);
        for (Monster m : monstersFront)           m.drawHpBar(shapeRenderer);
        for (Monster child : spawnedChildren)     child.drawHpBar(shapeRenderer);
        for (SplitMonster sm : splitMonstersBack) sm.drawHpBar(shapeRenderer);
        for (SplitMonster sm : splitMonstersMid)  sm.drawHpBar(shapeRenderer);

        if (bossActive) boss.drawHpBar(shapeRenderer);

        for (Hostage h : hostages) h.drawLabel(shapeRenderer);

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

        Color cColor = (hitHostageTimer > 0) ? Color.BLUE : new Color(1f, 0.1f, 0.1f, 0.95f);
        shapeRenderer.setColor(cColor);
        shapeRenderer.rect(aimX - 8f, aimY - 1.5f, 16f, 3f);
        shapeRenderer.rect(aimX - 1.5f, aimY - 8f, 3f, 16f);

        shapeRenderer.end();

        spriteBatch.begin();
        font.setColor(Color.WHITE);

        font.draw(spriteBatch, "Quái: " + aliveMonsters + "/" + totalMonsters, 14f, H - 14f);

        String lvlStr = "Level " + level;
        glyphLayout.setText(font, lvlStr);
        font.draw(spriteBatch, lvlStr, W - glyphLayout.width - 14f, H - 14f);

        String tmr = (int) waveTimer + "s";
        glyphLayout.setText(font, tmr);
        font.draw(spriteBatch, tmr, W / 2f - glyphLayout.width / 2f, H - 14f);

        font.draw(spriteBatch, "HP: " + playerHp, 14f, 46f);
        font.draw(spriteBatch, "Score: " + score, 14f, H - 36f);

        String ammoStr = ammo + "/" + maxAmmo;
        glyphLayout.setText(font, ammoStr);
        font.draw(spriteBatch, ammoStr, W - glyphLayout.width - 14f, 28f);

        if (hitHostageTimer > 0) {
            font.setColor(Color.BLUE);
            String warn = "BẮN TRÚNG CON TIN! -10 HP";
            glyphLayout.setText(font, warn);
            font.draw(spriteBatch, warn, (W - glyphLayout.width) / 2f, H / 2f + 50f);
            font.setColor(Color.WHITE);
        }

        if (bossActive && boss.isAlive()) {
            font.setColor(Color.PURPLE);
            String bossStr = "BOSS XUẤT HIỆN!";
            glyphLayout.setText(font, bossStr);
            font.draw(spriteBatch, bossStr, (W - glyphLayout.width) / 2f, H - 60f);
            font.setColor(Color.WHITE);
        }

        spriteBatch.end();

        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glViewport(viewport.getScreenX(), viewport.getScreenY(),
                          viewport.getScreenWidth(), viewport.getScreenHeight());
        sceneManager.render();
    }

    private void handleShoot() {
        if (ammo <= 0) return;
        ammo--;
        if (shootSound != null) shootSound.play();

        for (Hostage h : hostages) {
            if (h.isAlive() && h.isHit(aimX, aimY)) {
                playerHp -= 10; 
                hitHostageTimer = 0.5f;
                return;
            }
        }

        for (Monster m : monstersFront) {
            if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                if (m.hit(aimX, aimY)) { score += 10; return; }
            }
        }
        for (Monster child : spawnedChildren) {
            if (child.isAlive() && child.getBounds().contains(aimX, aimY)) {
                if (child.hit(aimX, aimY)) { score += 15; return; }
            }
        }

        boolean blockedByMidObs = OBS_BOX_LEFT.contains(aimX, aimY)
                                || OBS_BOXES_MID.contains(aimX, aimY)
                                || OBS_WHEELS.contains(aimX, aimY)
                                || OBS_HYDRANT.contains(aimX, aimY);

        if (!blockedByMidObs) {
            for (Monster m : monstersMid) {
                if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                    if (m.hit(aimX, aimY)) { score += 10; return; }
                }
            }
            for (SplitMonster sm : splitMonstersMid) {
                if (sm.isAlive() && sm.getBounds().contains(aimX, aimY)) {
                    if (sm.hit(aimX, aimY)) { score += 20; return; }
                }
            }
        }

        boolean blockedByWall = (aimY < WALL_COLLISION_HEIGHT);

        if (!blockedByWall) {
            for (Monster m : monstersBack) {
                if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                    if (m.hit(aimX, aimY)) { score += 10; return; }
                }
            }
            for (SplitMonster sm : splitMonstersBack) {
                if (sm.isAlive() && sm.getBounds().contains(aimX, aimY)) {
                    if (sm.hit(aimX, aimY)) { score += 20; return; }
                }
            }
            if (bossActive && boss.isAlive() && boss.getBounds().contains(aimX, aimY)) {
                if (boss.hit(aimX, aimY)) { score += 50; return; }
            }
        }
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
        fontBig.dispose();
        backgroundTexture.dispose();
        sceneManager.dispose();
        if (fgWall   != null) fgWall.dispose();
        if (fgBoxes  != null) fgBoxes.dispose();
        if (fgWheels != null) fgWheels.dispose();
        for (Monster m : monstersBack)            m.dispose();
        for (Monster m : monstersMid)             m.dispose();
        for (Monster m : monstersFront)           m.dispose();
        for (Monster child : spawnedChildren)     child.dispose();
        for (SplitMonster sm : splitMonstersBack) sm.dispose();
        for (SplitMonster sm : splitMonstersMid)  sm.dispose();
        for (Hostage h : hostages)                h.dispose();
        if (boss     != null) boss.dispose();
        if (gunAsset != null) gunAsset.dispose();
        if (shootSound != null) shootSound.dispose();
    }
}
