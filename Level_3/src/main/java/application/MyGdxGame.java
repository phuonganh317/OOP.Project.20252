package application;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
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

/**
 * ============================================================
 *  MyGdxGame – LEVEL 3: Đường Phố Đông Đúc
 * ============================================================
 *  Bối cảnh: phố bị tàn phá, xe cộ hư hỏng, biển neon.
 *  Điểm khó:
 *   - Tất cả loại kẻ địch: Quái thường + Quái phân thân + Boss
 *   - Số lượng quái tăng đáng kể (14 quái + 4 phân thân + Boss)
 *   - Con tin xuất hiện gây nhiễu tầm nhìn
 *   - Bắn trúng con tin → mất 10 HP
 *
 *  Tái sử dụng toàn bộ tài nguyên ảnh & âm thanh của Level 1.
 * ============================================================
 */
public class MyGdxGame extends ApplicationAdapter {

    // ── Render ──────────────────────────────────────────────
    private SpriteBatch   spriteBatch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont    font;
    private BitmapFont    fontBig;
    private GlyphLayout   glyphLayout;

    private Texture backgroundTexture;

    // Foreground – dùng lại ảnh Level 1 (wall, boxes, wheels)
    private ForegroundElement fgWall;
    private ForegroundElement fgBoxes;
    private ForegroundElement fgWheels;

    // ── Quái 3 tầng ─────────────────────────────────────────
    private Array<Monster>      monstersBack;   // tầng xa
    private Array<Monster>      monstersMid;    // tầng giữa
    private Array<Monster>      monstersFront;  // tầng trước

    // Quái phân thân (tầng giữa & trước)
    private Array<SplitMonster> splitMonstersBack;
    private Array<SplitMonster> splitMonstersMid;

    // Quái con sinh ra khi phân thân
    private Array<Monster> spawnedChildren = new Array<>();

    // Boss – xuất hiện từ đầu ở tầng xa (sẽ chờ đến khi quái thường gần hết)
    private Boss boss;
    private boolean bossActive = false; // Boss bắt đầu di chuyển khi quái thường < 5

    // Con tin
    private Array<Hostage> hostages;

    private int totalMonsters;
    private int aliveMonsters;

    // ── Vùng vật cản chặn đạn (giữ nguyên của Level 1) ─────
    private static final Rectangle OBS_BOX_LEFT  = new Rectangle(260f, 142f, 130f, 150f);
    private static final Rectangle OBS_BOXES_MID = new Rectangle(390f, 142f, 245f, 170f);
    private static final Rectangle OBS_WHEELS    = new Rectangle(680f, 130f, 215f, 135f);
    private static final Rectangle OBS_HYDRANT   = new Rectangle(366f, 126f,  65f,  95f);
    private static final float WALL_COLLISION_HEIGHT = 230f;

    // ── 3D Súng ─────────────────────────────────────────────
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

    // ── Chỉ số người chơi ───────────────────────────────────
    private int playerHp    = 100;
    private int maxPlayerHp = 100;

    // Level 3: 300 viên đạn – nhiều hơn Level 1 (35) vì kẻ địch nhiều
    private int ammo    = 300; 
    private int maxAmmo = 300;
    private int level   = 3;

    // ── Điểm số ─────────────────────────────────────────────
    private int score = 0;

    // ── Trạng thái game ─────────────────────────────────────
    private enum GameState { PLAYING, WIN, LOSE }
    private GameState gameState = GameState.PLAYING;

    // ── Âm thanh ────────────────────────────────────────────
    private Sound shootSound;

    private static final int W = 960;
    private static final int H = 540;

    // ── Màu nền "neon đêm" cho overlay ──────────────────────
    private float nightOverlayAlpha = 0f;
    private float nightTimer        = 0f;

    // ── Hiệu ứng rung màn hình khi bắn trúng con tin ────────
    private float hitHostageTimer = 0f;

    @Override
    public void create() {
        spriteBatch   = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font          = new BitmapFont();
        font.getData().setScale(1.4f);
        fontBig = new BitmapFont();
        fontBig.getData().setScale(3.0f);
        glyphLayout = new GlyphLayout();

        viewport = new FitViewport(W, H);

        // ── Background: tái sử dụng City1.png của Level 1 ──
        // (Sau này thay bằng ảnh đường phố khi có)
        backgroundTexture = new Texture(Gdx.files.internal("City_ruin.png"));

        // ── Foreground: tái sử dụng của Level 1 ─────────────
        fgWall   = new ForegroundElement("wall1_crop.png",   0f,   0f, 960f, 456f);
        fgBoxes  = new ForegroundElement("boxes_crop.png",   0f, 142f, 960f, 294f);
        fgWheels = new ForegroundElement("wheels_crop.png", 354f, 102f, 536f, 192f);

        // ── Quái thường – 3 tầng, nhiều hơn Level 1 ─────────
        // Tầng Back: 4 con (Level 1 có 3)
        monstersBack = new Array<>();
        monstersBack.add(new Monster( 30f, 240f));
        monstersBack.add(new Monster(200f, 240f));
        monstersBack.add(new Monster(430f, 240f));
        monstersBack.add(new Monster(620f, 240f));

        // Tầng Mid: 4 con (Level 1 có 4)
        monstersMid = new Array<>();
        monstersMid.add(new Monster( 60f, 195f));
        monstersMid.add(new Monster(220f, 195f));
        monstersMid.add(new Monster(390f, 195f));
        monstersMid.add(new Monster(570f, 195f));

        // Tầng Front: 3 con (Level 1 có 3)
        monstersFront = new Array<>();
        monstersFront.add(new Monster(100f, 90f));
        monstersFront.add(new Monster(320f, 90f));
        monstersFront.add(new Monster(550f, 90f));

        // ── Quái phân thân – 2 tầng ──────────────────────────
        // Tầng Back: 2 con phân thân
        splitMonstersBack = new Array<>();
        splitMonstersBack.add(new SplitMonster(120f, 245f));
        splitMonstersBack.add(new SplitMonster(700f, 245f));

        // Tầng Mid: 2 con phân thân
        splitMonstersMid = new Array<>();
        splitMonstersMid.add(new SplitMonster(160f, 200f));
        splitMonstersMid.add(new SplitMonster(600f, 200f));

        // ── Con tin – 3 con, tầng giữa ───────────────────────
        hostages = new Array<>();
        hostages.add(new Hostage(350f, 195f));
        hostages.add(new Hostage(500f,  90f));
        hostages.add(new Hostage(250f, 240f));

        // ── Boss – xuất hiện ở tầng xa, ban đầu "ẩn" ─────────
        boss = new Boss(450f, 255f);
        // Boss chưa active (chưa di chuyển) cho đến khi < 5 quái thường sống

        // ── Tổng số quái (không tính con tin và Boss) ─────────
        totalMonsters = monstersBack.size + monstersMid.size + monstersFront.size
                      + splitMonstersBack.size + splitMonstersMid.size;
        aliveMonsters = totalMonsters;

        // ── 3D Súng ──────────────────────────────────────────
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

        // ── Âm thanh: tái sử dụng của Level 1 ───────────────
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

    // ─────────────────────────────────────────────────────────
    //  UPDATE
    // ─────────────────────────────────────────────────────────
    private void updateGame(float dt) {
        // Lấy tọa độ chuột
        tempVec.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(tempVec);
        aimX = tempVec.x;
        aimY = tempVec.y;

        // Bắn
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            handleShoot();
        }

        // Đếm quái còn sống (không tính Boss)
        aliveMonsters = 0;
        for (Monster m : monstersBack)       { m.update(dt); if (m.isAlive()) aliveMonsters++; }
        for (Monster m : monstersMid)        { m.update(dt); if (m.isAlive()) aliveMonsters++; }
        for (Monster m : monstersFront)      { m.update(dt); if (m.isAlive()) aliveMonsters++; }
        for (SplitMonster sm : splitMonstersBack) {
            sm.update(dt);
            if (sm.isAlive()) aliveMonsters++;
            // Nhận con phân thân mới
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

        // Cập nhật con tin
        for (Hostage h : hostages) h.update(dt);

        // Kích hoạt Boss khi quái thường < 5
        if (!bossActive && aliveMonsters < 5) {
            bossActive = true;
            totalMonsters++; // Boss tính vào tổng
        }

        if (bossActive) boss.update(dt);

        // Giảm timer hiệu ứng bắn trúng con tin
        if (hitHostageTimer > 0) hitHostageTimer -= dt;

        // Cập nhật 3D súng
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

        // ── Kiểm tra điều kiện thắng / thua ──────────────────
        boolean allNormalDead = (aliveMonsters == 0);
        boolean bossDead      = !boss.isAlive();
        if (bossActive && bossDead && allNormalDead) {
            gameState = GameState.WIN;
        }
        if (playerHp <= 0) {
            gameState = GameState.LOSE;
        }
    }

    // ─────────────────────────────────────────────────────────
    //  SHOOT
    // ─────────────────────────────────────────────────────────
    private void handleShoot() {
        if (ammo <= 0) return;
        ammo--;
        if (shootSound != null) shootSound.play();

        // 0. Kiểm tra con tin trước
        for (Hostage h : hostages) {
            if (h.isAlive() && h.isHit(aimX, aimY)) {
                playerHp -= 10; // Phạt bắn trúng con tin
                hitHostageTimer = 0.5f;
                return;
            }
        }

        // 1. Tầng Front: quái thường
        for (Monster m : monstersFront) {
            if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                if (m.hit(aimX, aimY)) { score += 10; return; }
            }
        }
        // 1b. Tầng Front: quái con phân thân (ở tầng front)
        for (Monster child : spawnedChildren) {
            if (child.isAlive() && child.getBounds().contains(aimX, aimY)) {
                if (child.hit(aimX, aimY)) { score += 15; return; }
            }
        }

        // Kiểm tra vật cản tầng Mid
        boolean blockedByMidObs = OBS_BOX_LEFT.contains(aimX, aimY)
                                || OBS_BOXES_MID.contains(aimX, aimY)
                                || OBS_WHEELS.contains(aimX, aimY)
                                || OBS_HYDRANT.contains(aimX, aimY);

        if (!blockedByMidObs) {
            // 2. Tầng Mid: quái thường
            for (Monster m : monstersMid) {
                if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                    if (m.hit(aimX, aimY)) { score += 10; return; }
                }
            }
            // 2b. Tầng Mid: quái phân thân
            for (SplitMonster sm : splitMonstersMid) {
                if (sm.isAlive() && sm.getBounds().contains(aimX, aimY)) {
                    if (sm.hit(aimX, aimY)) { score += 20; return; }
                }
            }
        }

        // Kiểm tra tường
        boolean blockedByWall = (aimY < WALL_COLLISION_HEIGHT);

        if (!blockedByWall) {
            // 3. Tầng Back: quái thường
            for (Monster m : monstersBack) {
                if (m.isAlive() && m.getBounds().contains(aimX, aimY)) {
                    if (m.hit(aimX, aimY)) { score += 10; return; }
                }
            }
            // 3b. Tầng Back: quái phân thân
            for (SplitMonster sm : splitMonstersBack) {
                if (sm.isAlive() && sm.getBounds().contains(aimX, aimY)) {
                    if (sm.hit(aimX, aimY)) { score += 20; return; }
                }
            }
            // 4. Boss (ở tầng xa)
            if (bossActive && boss.isAlive() && boss.getBounds().contains(aimX, aimY)) {
                if (boss.hit(aimX, aimY)) { score += 50; return; }
            }
        }
    }

    // ─────────────────────────────────────────────────────────
    //  DRAW
    // ─────────────────────────────────────────────────────────
    private void drawGame(float dt) {
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);

        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);
        spriteBatch.begin();

        // Hiệu ứng đỏ khi bắn trúng con tin
        if (hitHostageTimer > 0) {
            spriteBatch.setColor(1f, 0.4f, 0.4f, 1f);
        }

        // Background
        spriteBatch.draw(backgroundTexture, 0, 0, W, H);
        spriteBatch.setColor(Color.WHITE);

        // Tầng Back
        if (bossActive) boss.draw(spriteBatch);
        for (Monster m : monstersBack)        m.draw(spriteBatch);
        for (SplitMonster sm : splitMonstersBack) sm.draw(spriteBatch);

        fgWall.draw(spriteBatch);

        // Tầng Mid
        for (Monster m : monstersMid)         m.draw(spriteBatch);
        for (SplitMonster sm : splitMonstersMid)  sm.draw(spriteBatch);

        fgBoxes.draw(spriteBatch);
        fgWheels.draw(spriteBatch);

        // Tầng Front
        for (Monster m : monstersFront)       m.draw(spriteBatch);
        for (Monster child : spawnedChildren) child.draw(spriteBatch);
        for (Hostage h : hostages)            h.draw(spriteBatch);

        spriteBatch.end();

        // ── ShapeRenderer: thanh máu + HUD hình học ──────────
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Thanh máu quái thường
        for (Monster m : monstersBack)            m.drawHpBar(shapeRenderer);
        for (Monster m : monstersMid)             m.drawHpBar(shapeRenderer);
        for (Monster m : monstersFront)           m.drawHpBar(shapeRenderer);
        for (Monster child : spawnedChildren)     child.drawHpBar(shapeRenderer);
        for (SplitMonster sm : splitMonstersBack) sm.drawHpBar(shapeRenderer);
        for (SplitMonster sm : splitMonstersMid)  sm.drawHpBar(shapeRenderer);

        // Thanh máu Boss
        if (bossActive) boss.drawHpBar(shapeRenderer);

        // Label con tin
        for (Hostage h : hostages) h.drawLabel(shapeRenderer);

        // ── Thanh HP người chơi ───────────────────────────────
        shapeRenderer.setColor(0.25f, 0.25f, 0.25f, 0.85f);
        shapeRenderer.rect(14f, 14f, 180f, 14f);
        float hpR = (float) playerHp / maxPlayerHp;
        shapeRenderer.setColor(hpR > 0.5f ? Color.GREEN : hpR > 0.25f ? Color.YELLOW : Color.RED);
        shapeRenderer.rect(14f, 14f, 180f * hpR, 14f);

        // ── Thanh đạn ────────────────────────────────────────
        shapeRenderer.setColor(0.25f, 0.25f, 0.25f, 0.85f);
        shapeRenderer.rect(W - 134f, 32f, 120f, 8f);
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(W - 134f, 32f, 120f * ((float) ammo / maxAmmo), 8f);

        // ── Crosshair ────────────────────────────────────────
        Color cColor = (hitHostageTimer > 0) ? Color.BLUE : new Color(1f, 0.1f, 0.1f, 0.95f);
        shapeRenderer.setColor(cColor);
        shapeRenderer.rect(aimX - 8f, aimY - 1.5f, 16f, 3f);
        shapeRenderer.rect(aimX - 1.5f, aimY - 8f, 3f, 16f);

        shapeRenderer.end();

        // ── HUD chữ ───────────────────────────────────────────
        spriteBatch.begin();
        font.setColor(Color.WHITE);

        // Số quái / tổng
        font.draw(spriteBatch, "Quái: " + aliveMonsters + "/" + totalMonsters, 14f, H - 14f);

        // Level
        String lvlStr = "Level " + level;
        glyphLayout.setText(font, lvlStr);
        font.draw(spriteBatch, lvlStr, W - glyphLayout.width - 14f, H - 14f);

        // HP
        font.draw(spriteBatch, "HP: " + playerHp, 14f, 46f);

        // Score
        font.draw(spriteBatch, "Score: " + score, 14f, H - 36f);

        // Đạn
        String ammoStr = ammo + "/" + maxAmmo;
        glyphLayout.setText(font, ammoStr);
        font.draw(spriteBatch, ammoStr, W - glyphLayout.width - 14f, 28f);

        // Cảnh báo khi bắn trúng con tin
        if (hitHostageTimer > 0) {
            font.setColor(Color.BLUE);
            String warn = "⚠ BẮN TRÚNG CON TIN! -10 HP";
            glyphLayout.setText(font, warn);
            font.draw(spriteBatch, warn, (W - glyphLayout.width) / 2f, H / 2f + 50f);
            font.setColor(Color.WHITE);
        }

        // Thông báo Boss
        if (bossActive && boss.isAlive()) {
            font.setColor(Color.PURPLE);
            String bossStr = "★ BOSS XUẤT HIỆN! ★";
            glyphLayout.setText(font, bossStr);
            font.draw(spriteBatch, bossStr, (W - glyphLayout.width) / 2f, H - 60f);
            font.setColor(Color.WHITE);
        }

        spriteBatch.end();

        // ── 3D Súng ──────────────────────────────────────────
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glViewport(viewport.getScreenX(), viewport.getScreenY(),
                          viewport.getScreenWidth(), viewport.getScreenHeight());
        sceneManager.render();
    }

    // ─────────────────────────────────────────────────────────
    //  MÀN HÌNH THẮNG / THUA
    // ─────────────────────────────────────────────────────────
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

        // Điều hướng replay / exit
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
        camera3D.viewportWidth  = width;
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
