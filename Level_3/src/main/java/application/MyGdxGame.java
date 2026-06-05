package application;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.MathUtils;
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

public class MyGdxGame extends ApplicationAdapter {
    private SpriteBatch   spriteBatch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont    font;
    private BitmapFont    fontBig;
    private GlyphLayout   glyphLayout;

    private Texture backgroundTexture;

    // Foreground obstacles - Cua Lo Beach
    private Array<ForegroundElement> obstacles;

    // Monsters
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

    // Hitboxes
    private static final Rectangle OBS_BOAT1     = new Rectangle(750f, 50f, 180f, 150f);
    private static final Rectangle OBS_SANDCASTLE1 = new Rectangle(500f, 40f, 160f, 140f);
    private static final Rectangle OBS_CHAIR1    = new Rectangle(20f, 30f, 150f, 150f);
    private static final Rectangle OBS_UMBRELLA1 = new Rectangle(350f, 120f, 180f, 180f);
    private static final Rectangle OBS_TREE1     = new Rectangle(150f, 140f, 150f, 150f);
    private static final Rectangle OBS_BOAT2     = new Rectangle(800f, 130f, 150f, 150f);
    private static final Rectangle OBS_TREE2     = new Rectangle(50f,  180f, 150f, 150f);
    private static final Rectangle OBS_UMBRELLA2 = new Rectangle(600f, 170f, 150f, 150f);
    private static final Rectangle OBS_CHAIR2    = new Rectangle(450f, 190f, 150f, 150f);
    private static final Rectangle OBS_SANDCASTLE2 = new Rectangle(250f, 180f, 150f, 150f);

    // Gun & 3D Space
    private SceneManager      sceneManager;
    private PerspectiveCamera camera3D;
    private SceneAsset        gunAsset;
    private Scene             gunScene;
    private com.badlogic.gdx.graphics.g3d.environment.DirectionalLight light;
    private Vector3 gunPosition3D   = new Vector3();
    private Vector3 gunFacingDir    = new Vector3();
    private Vector3 targetPointer3D = new Vector3();

    private Vector3 tempVec = new Vector3();
    private Viewport viewport;
    private float aimX, aimY;

    private int playerHp = 100;
    private int maxPlayerHp = 100;
    private int ammo = 147; 
    private int maxAmmo = 147;
    private int level = 3;
    private float timeLeft = 420f;
    private float maxTime = 420f;

    private int score = 0;
    private enum GameState { PLAYING, WIN, LOSE }
    private GameState gameState = GameState.PLAYING;
    private Sound shootSound;
    private static final int W = 960;
    private static final int H = 540;

    private float hitHostageTimer = 0f;
    private float damageFlashTimer = 0f;
    private float slashEffectTimer = 0f;

    @Override
    public void create() {
        playerHp = 100;
        ammo = 147;
        maxAmmo = 147;
        score = 0;
        timeLeft = 420f;
        maxTime = 420f;
        bossActive = false;

        spriteBatch   = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font          = new BitmapFont();
        font.getData().setScale(1.4f);
        fontBig = new BitmapFont();
        fontBig.getData().setScale(3.0f);
        glyphLayout = new GlyphLayout();
        viewport = new FitViewport(W, H);

        backgroundTexture = new Texture(Gdx.files.internal("cualo_beach_bg_ruin.png"));

        obstacles = new Array<>();
        String[] obstacleTypes = {
            "coracle_ruin", "beach_umbrella_ruin", 
            "beach_chair_ruin", "coconut_tree_ruin"
        };
        for (int i = 0; i < 10; i++) {
            float ox = MathUtils.random(10f, 850f);
            float oy = MathUtils.random(20f, 220f);
            String type = obstacleTypes[MathUtils.random(0, obstacleTypes.length - 1)];
            String imgPath = oy >= 130f ? type + "_water.png" : type + "_sand.png";
            obstacles.add(new ForegroundElement(imgPath, ox, oy, 150f, 150f));
        }
        obstacles.sort(new java.util.Comparator<ForegroundElement>() {
            @Override
            public int compare(ForegroundElement o1, ForegroundElement o2) {
                return Float.compare(o2.getY(), o1.getY());
            }
        });

        monstersBack = new Array<>();
        monstersBack.add(new Monster( 30f, 240f));
        monstersBack.add(new Monster(150f, 240f));
        monstersBack.add(new Monster(280f, 240f));
        monstersBack.add(new Monster(430f, 240f));
        monstersBack.add(new Monster(620f, 240f));
        monstersBack.add(new Monster(750f, 240f));

        monstersMid = new Array<>();
        monstersMid.add(new Monster( 60f, 195f));
        monstersMid.add(new Monster(180f, 195f));
        monstersMid.add(new Monster(290f, 195f));
        monstersMid.add(new Monster(410f, 195f));
        monstersMid.add(new Monster(570f, 195f));
        monstersMid.add(new Monster(680f, 195f));

        monstersFront = new Array<>();
        monstersFront.add(new Monster(100f, 90f));
        monstersFront.add(new Monster(250f, 90f));
        monstersFront.add(new Monster(400f, 90f));
        monstersFront.add(new Monster(550f, 90f));
        monstersFront.add(new Monster(700f, 90f));

        splitMonstersBack = new Array<>();
        splitMonstersBack.add(new SplitMonster(120f, 245f));
        splitMonstersBack.add(new SplitMonster(700f, 245f));

        splitMonstersMid = new Array<>();
        splitMonstersMid.add(new SplitMonster(160f, 200f));
        splitMonstersMid.add(new SplitMonster(600f, 200f));

        hostages = new Array<>();
        hostages.add(new Hostage(350f, 195f, "beachgoer1.png", "beachgoer1.png"));
        hostages.add(new Hostage(500f,  90f, "beachgoer2.png", "beachgoer2.png"));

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
        } catch (Exception e) {
            System.err.println("Lỗi load súng: " + e.getMessage());
        }

        shootSound = Gdx.audio.newSound(Gdx.files.internal("sounds/shoot.mp3"));
    }

    @Override
    public void render() {
        ScreenUtils.clear(0, 0, 0, 1, true);
        float dt = Gdx.graphics.getDeltaTime();

        if (gameState == GameState.PLAYING) {
            updateGame(dt);
        }

        drawGame(dt);

        if (gameState != GameState.PLAYING) {
            drawEndScreen();
        }
    }

    private void updateGame(float dt) {
        timeLeft -= dt;
        if (timeLeft <= 0) {
            timeLeft = 0;
            playerHp = 0;
        }

        // Phím tắt tạm (Cheat): Nhấn B để nhảy thẳng đến Boss
        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            monstersBack.clear();
            monstersMid.clear();
            monstersFront.clear();
            splitMonstersBack.clear();
            splitMonstersMid.clear();
            spawnedChildren.clear();
        }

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

        if (!bossActive && aliveMonsters == 0) {
            bossActive = true;
            totalMonsters++; 
            ammo = 120;
            maxAmmo = 120;
            timeLeft = 300f;
            maxTime = 300f;
        }

        if (bossActive) {
            boss.update(dt);
            if (boss.consumeAttack()) {
                playerHp -= 3;
                damageFlashTimer = 0.5f;
                slashEffectTimer = 0.4f;
            }
        }

        if (hitHostageTimer > 0) hitHostageTimer -= dt;
        if (damageFlashTimer > 0) damageFlashTimer -= dt;
        if (slashEffectTimer > 0) slashEffectTimer -= dt;

        boolean allNormalDead = (aliveMonsters == 0);
        boolean bossDead      = !boss.isAlive();
        if (bossActive && bossDead && allNormalDead) {
            gameState = GameState.WIN;
        }
        if (playerHp <= 0) {
            gameState = GameState.LOSE;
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
    }

    private void handleShoot() {
        if (ammo <= 0) return;
        ammo--;
        if (shootSound != null) shootSound.play();

        boolean blockedByFrontObs = OBS_BOAT1.contains(aimX, aimY) || OBS_SANDCASTLE1.contains(aimX, aimY) || OBS_CHAIR1.contains(aimX, aimY);
        if (blockedByFrontObs) return;

        for (Hostage h : hostages) {
            if (h.isAlive() && h.isHit(aimX, aimY)) {
                playerHp -= 10;
                hitHostageTimer = 1.0f;
                damageFlashTimer = 0.5f;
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

        boolean blockedByMidObs = OBS_UMBRELLA1.contains(aimX, aimY) || OBS_TREE1.contains(aimX, aimY) || OBS_BOAT2.contains(aimX, aimY);
        if (blockedByMidObs) return;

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

        boolean blockedByBackObs = OBS_TREE2.contains(aimX, aimY) || OBS_UMBRELLA2.contains(aimX, aimY) || OBS_CHAIR2.contains(aimX, aimY) || OBS_SANDCASTLE2.contains(aimX, aimY);
        if (blockedByBackObs) return;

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

    private void drawGame(float dt) {
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);

        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);
        spriteBatch.begin();

        if (damageFlashTimer > 0) {
            spriteBatch.setColor(1f, 0.4f, 0.4f, 1f);
        }

        spriteBatch.draw(backgroundTexture, 0, 0, W, H);
        spriteBatch.setColor(Color.WHITE);

        if (bossActive && boss.getY() >= 200) boss.draw(spriteBatch);
        for (Monster m : monstersBack)        m.draw(spriteBatch);
        for (SplitMonster sm : splitMonstersBack) sm.draw(spriteBatch);

        spriteBatch.setColor(0.5f, 0.5f, 0.55f, 1f);
        for (ForegroundElement obs : obstacles) {
            if (obs.getY() >= 180) obs.draw(spriteBatch);
        }
        spriteBatch.setColor(Color.WHITE);

        for (Monster m : monstersMid)         m.draw(spriteBatch);
        for (SplitMonster sm : splitMonstersMid)  sm.draw(spriteBatch);
        if (bossActive && boss.getY() >= 100 && boss.getY() < 200) boss.draw(spriteBatch);
        spriteBatch.setColor(0.5f, 0.5f, 0.55f, 1f);
        for (ForegroundElement obs : obstacles) {
            if (obs.getY() >= 100 && obs.getY() < 180) obs.draw(spriteBatch);
        }
        spriteBatch.setColor(Color.WHITE);

        for (Monster m : monstersFront)       m.draw(spriteBatch);
        for (Monster child : spawnedChildren) child.draw(spriteBatch);
        for (Hostage h : hostages)            h.draw(spriteBatch);
        if (bossActive && boss.getY() < 100) boss.draw(spriteBatch);
        spriteBatch.setColor(0.5f, 0.5f, 0.55f, 1f);
        for (ForegroundElement obs : obstacles) {
            if (obs.getY() < 100) obs.draw(spriteBatch);
        }
        spriteBatch.setColor(Color.WHITE);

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

        float barWidth = 400f;
        float barHeight = 12f;
        float barX = (W - barWidth) / 2f;
        float barY = H - 20f;
        shapeRenderer.setColor(0.25f, 0.25f, 0.25f, 0.85f);
        shapeRenderer.rect(barX, barY, barWidth, barHeight);
        float timeRatio = timeLeft / maxTime;
        shapeRenderer.setColor(timeRatio > 0.5f ? Color.SKY : timeRatio > 0.25f ? Color.ORANGE : Color.RED);
        shapeRenderer.rect(barX, barY, barWidth * timeRatio, barHeight);

        shapeRenderer.setColor(0.25f, 0.25f, 0.25f, 0.85f);
        shapeRenderer.rect(14f, 14f, 180f, 14f);
        float hpR = (float) playerHp / maxPlayerHp;
        shapeRenderer.setColor(hpR > 0.5f ? Color.GREEN : hpR > 0.25f ? Color.YELLOW : Color.RED);
        shapeRenderer.rect(14f, 14f, 180f * hpR, 14f);

        shapeRenderer.setColor(0.25f, 0.25f, 0.25f, 0.85f);
        shapeRenderer.rect(W - 134f, 32f, 120f, 8f);
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(W - 134f, 32f, 120f * ((float) ammo / maxAmmo), 8f);

        Color cColor = (damageFlashTimer > 0) ? Color.BLUE : new Color(1f, 0.1f, 0.1f, 0.95f);
        shapeRenderer.setColor(cColor);
        shapeRenderer.rect(aimX - 8f, aimY - 1.5f, 16f, 3f);
        shapeRenderer.rect(aimX - 1.5f, aimY - 8f, 3f, 16f);

        if (slashEffectTimer > 0) {
            float cx = W / 2f;
            float cy = H / 2f;
            float progress = 1f - (slashEffectTimer / 0.4f);
            float length = 600f * progress + 100f; 
            float thickness = 25f * (slashEffectTimer / 0.4f);
            
            shapeRenderer.setColor(1f, 1f, 1f, slashEffectTimer / 0.4f);
            shapeRenderer.rectLine(cx - length/2, cy - length/2, cx + length/2, cy + length/2, thickness);
            shapeRenderer.setColor(1f, 0f, 0f, slashEffectTimer / 0.4f);
            shapeRenderer.rectLine(cx - length/2, cy + length/2, cx + length/2, cy - length/2, thickness);
        }

        shapeRenderer.end();

        spriteBatch.begin();
        font.setColor(Color.WHITE);

        font.setColor(Color.CYAN);
        for (Hostage h : hostages) {
            if (h.isAlive() && h.isVisible()) {
                glyphLayout.setText(font, "HELP!");
                font.draw(spriteBatch, "HELP!", h.getX() + (h.getWidth() - glyphLayout.width) / 2f, h.getY() + h.getHeight() + 25f);
            }
        }
        font.setColor(Color.WHITE);

        font.draw(spriteBatch, "Quái: " + aliveMonsters + "/" + totalMonsters, 14f, H - 14f);

        String lvlStr = "Level " + level;
        glyphLayout.setText(font, lvlStr);
        font.draw(spriteBatch, lvlStr, W - glyphLayout.width - 14f, H - 14f);

        font.draw(spriteBatch, "HP: " + playerHp, 14f, 46f);
        font.draw(spriteBatch, "Score: " + score, 14f, H - 36f);

        int minutes = (int) (timeLeft / 60);
        int seconds = (int) (timeLeft % 60);
        String timeStr = String.format("%02d:%02d", minutes, seconds);
        glyphLayout.setText(font, timeStr);
        font.draw(spriteBatch, timeStr, (W - glyphLayout.width) / 2f, H - 25f);

        String ammoStr = ammo + "/" + maxAmmo;
        glyphLayout.setText(font, ammoStr);
        font.draw(spriteBatch, ammoStr, W - glyphLayout.width - 14f, 28f);

        if (hitHostageTimer > 0) {
            fontBig.setColor(Color.RED);
            String warn = "WARNING: HIT HOSTAGE! -10 HP";
            glyphLayout.setText(fontBig, warn);
            fontBig.draw(spriteBatch, warn, (W - glyphLayout.width) / 2f, H / 2f + 50f);
            fontBig.setColor(Color.WHITE);
        }

        if (bossActive && boss.isAlive() && (maxTime - timeLeft) <= 5f) {
            String bossStr = "BOSS";
            
            float timeElapsed = maxTime - timeLeft;
            float scale = 4.0f + 0.8f * MathUtils.sin(timeElapsed * 15f);
            fontBig.getData().setScale(scale);
            
            glyphLayout.setText(fontBig, bossStr);
            float tWidth = glyphLayout.width;
            float tHeight = glyphLayout.height;
            float tX = (W - tWidth) / 2f;
            float tY = H - 60f + 15f * Math.abs(MathUtils.sin(timeElapsed * 10f));

            spriteBatch.end();

            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            
            float pulse = 0.6f + 0.3f * MathUtils.sin(timeElapsed * 12f);
            shapeRenderer.setColor(0.6f, 0.0f, 0.8f, pulse);
            
            float padX = 40f;
            float padY = 20f;
            shapeRenderer.rect(tX - padX, tY - tHeight - padY, tWidth + padX * 2, tHeight + padY * 2);
            shapeRenderer.end();

            spriteBatch.begin();
            fontBig.setColor(Color.WHITE);
            fontBig.draw(spriteBatch, bossStr, tX, tY);
            fontBig.setColor(Color.WHITE);
            
            fontBig.getData().setScale(3.0f);
        }

        spriteBatch.end();

        Gdx.gl.glClear(GL20.GL_DEPTH_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glViewport(viewport.getScreenX(), viewport.getScreenY(), viewport.getScreenWidth(), viewport.getScreenHeight());
        sceneManager.render();
    }

    private void drawEndScreen() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (gameState == GameState.WIN) {
            shapeRenderer.setColor(0f, 0.1f, 0f, 0.75f);
        } else {
            shapeRenderer.setColor(0.15f, 0f, 0f, 0.75f);
        }
        shapeRenderer.rect(0, 0, W, H);
        shapeRenderer.end();

        spriteBatch.begin();

        String title = (gameState == GameState.WIN)
                ? "CHIẾN THẮNG!" : "THẤT BẠI";
        fontBig.setColor(gameState == GameState.WIN ? Color.YELLOW : Color.RED);
        glyphLayout.setText(fontBig, title);
        fontBig.draw(spriteBatch, title, (W - glyphLayout.width) / 2f, H / 2f + 80f);

        font.setColor(Color.WHITE);
        String info = "Score: " + score
                + "   HP còn lại: " + playerHp
                + "   Đạn còn: " + ammo;
        glyphLayout.setText(font, info);
        font.draw(spriteBatch, info, (W - glyphLayout.width) / 2f, H / 2f);

        String sub = "Nhấn R để chơi lại  |  ESC để thoát";
        glyphLayout.setText(font, sub);
        font.setColor(Color.LIGHT_GRAY);
        font.draw(spriteBatch, sub, (W - glyphLayout.width) / 2f, H / 2f - 40f);

        spriteBatch.end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            Gdx.app.postRunnable(() -> {
                dispose();
                create();
                gameState = GameState.PLAYING;
            });
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        camera3D.viewportWidth = width;
        camera3D.viewportHeight = height;
        camera3D.update();
    }

    @Override
    public void dispose() {
        spriteBatch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        fontBig.dispose();
        backgroundTexture.dispose();
        sceneManager.dispose();
        if (gunAsset != null) gunAsset.dispose();
        if (obstacles != null) {
            for (ForegroundElement obs : obstacles) {
                obs.dispose();
            }
        }
        for (Monster m : monstersBack)            m.dispose();
        for (Monster m : monstersMid)             m.dispose();
        for (Monster m : monstersFront)           m.dispose();
        for (Monster child : spawnedChildren)     child.dispose();
        for (SplitMonster sm : splitMonstersBack) sm.dispose();
        for (SplitMonster sm : splitMonstersMid)  sm.dispose();
        for (Hostage h : hostages)                h.dispose();
        if (boss     != null) boss.dispose();
        if (shootSound != null) shootSound.dispose();
    }
}
