package com.skydiver000903.app1561.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.skydiver000903.app1561.Constants;
import com.skydiver000903.app1561.GameState;
import com.skydiver000903.app1561.MainGame;
import com.skydiver000903.app1561.UiFactory;
import com.skydiver000903.app1561.ZoneType;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public abstract class BaseGameScreen implements Screen {

    protected final MainGame game;

    // ── Zone parameters (set by subclass before calling initGame()) ────────────
    protected float  fallSpeed;
    protected float  platformDriftSpeed;
    protected float  gapWidth;
    protected float  platformSpacing;
    protected int    coinsMin, coinsMax;
    protected String bgPath;

    // ── Camera / viewport / stage ──────────────────────────────────────────────
    protected OrthographicCamera camera;
    protected StretchViewport    viewport;
    protected Stage              stage;
    protected ShapeRenderer      sr;

    // ── Diver constants ────────────────────────────────────────────────────────
    protected static final float DIVER_Y          = 620f;
    protected static final float DIVER_VISUAL     = 26f;   // visual "radius"
    protected static final float HIT_HALF         = 18f;   // collision half-size
    protected static final float PIXELS_PER_METRE = 10f;

    // ── Diver state ────────────────────────────────────────────────────────────
    protected float diverX;

    // ── Game state ─────────────────────────────────────────────────────────────
    protected float   distanceFallen;
    protected int     score;
    protected int     coinsCollected;
    protected int     gemsCollected;
    protected boolean gameOver;
    protected boolean transitioning;
    protected float   crashTimer;
    protected float   crashAngle;
    protected boolean paused;

    // ── Power-up (0=none 1=parachute 2=magnet 3=shield) ───────────────────────
    protected int   activePowerUp;
    protected float powerUpTimer;

    // ── Game-object arrays ─────────────────────────────────────────────────────
    protected final Array<PlatformData> platforms = new Array<>();
    protected final Array<CoinData>     coins     = new Array<>();
    protected final Array<CapsuleData>  capsules  = new Array<>();

    // ── HUD labels (updated each frame) ───────────────────────────────────────
    private Label scoreLabel;
    private Label distLabel;

    // ── Tilt input ────────────────────────────────────────────────────────────
    protected float sensitivityScale;
    /** Extra horizontal velocity applied for one frame (wind gust etc.). */
    protected float windVelX = 0f;
    /** Probability [0..1] that a newly spawned coin is a gem (Underground sets 0.2). */
    protected float gemProbability = 0f;

    // ══════════════════════════════════════════════════════════════════════════
    //  Inner data classes
    // ══════════════════════════════════════════════════════════════════════════

    protected static class PlatformData {
        float   gapX, y, driftDir, driftSpeed;
        boolean crumbling, destroyed;
        float   crumbleTimer = Constants.STORM_CRUMBLE_TIME;
    }

    protected static class CoinData {
        float   x, y;
        boolean collected, isGem;
        CoinData(float x, float y, boolean gem) { this.x=x; this.y=y; isGem=gem; }
    }

    protected static class CapsuleData {
        float   x, y;
        int     type;        // 0=parachute 1=magnet 2=shield
        boolean collected;
        CapsuleData(float x, float y, int t) { this.x=x; this.y=y; type=t; }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Constructor
    // ══════════════════════════════════════════════════════════════════════════

    protected BaseGameScreen(MainGame game, GameState incoming) {
        this.game = game;
        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        if (incoming != null) {
            distanceFallen = incoming.distanceFallen;
            score          = incoming.score;
            coinsCollected = incoming.coinsCollected;
            gemsCollected  = incoming.gemsCollected;
        }

        int sens = Gdx.app.getPreferences(Constants.PREFS_NAME)
                .getInteger(Constants.PREF_TILT_SENSITIVITY, Constants.TILT_SENSITIVITY_DEFAULT);
        sensitivityScale = Constants.TILT_SENSITIVITY_MIN + (sens - 1) * Constants.TILT_SENSITIVITY_STEP;
        diverX = Constants.WORLD_WIDTH / 2f;
    }

    /** Call at end of subclass constructor, AFTER setting zone params. */
    protected void initGame() {
        if (!game.manager.isLoaded(bgPath)) {
            game.manager.load(bgPath, Texture.class);
            game.manager.finishLoading();
        }
        buildHUD();
        registerInput();
        fillPlatforms();
        initZoneSpecifics();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Abstract zone interface
    // ══════════════════════════════════════════════════════════════════════════

    protected abstract Color  getPlatformColor();
    protected abstract void   initZoneSpecifics();
    protected abstract void   updateZoneSpecifics(float delta);
    /** Called inside an active ShapeRenderer.begin(Filled) block. */
    protected abstract void   drawZoneSpecifics();
    protected abstract void   checkZoneTransition();
    protected abstract ZoneType zoneType();

    // ══════════════════════════════════════════════════════════════════════════
    //  Initialisation helpers
    // ══════════════════════════════════════════════════════════════════════════

    private void fillPlatforms() {
        platforms.clear();
        coins.clear();
        capsules.clear();
        // Pre-fill screen from bottom to top
        float y = -Constants.PLATFORM_HEIGHT;
        while (y < Constants.WORLD_HEIGHT) {
            spawnPlatformAt(y);
            y += platformSpacing;
        }
    }

    private void spawnPlatformAt(float y) {
        PlatformData p = new PlatformData();
        p.y          = y;
        p.gapX       = MathUtils.random(20f, Constants.WORLD_WIDTH - gapWidth - 20f);
        p.driftDir   = MathUtils.randomBoolean() ? 1f : -1f;
        p.driftSpeed = platformDriftSpeed * MathUtils.random(0.5f, 1.0f);
        platforms.add(p);
        spawnCoinsAbove(p);
    }

    private void spawnCoinsAbove(PlatformData p) {
        int count = MathUtils.random(coinsMin, coinsMax);
        for (int i = 0; i < count; i++) {
            float margin = Constants.COIN_RADIUS * 2f;
            float cx = p.gapX + MathUtils.random(margin, gapWidth - margin);
            float cy = p.y + Constants.PLATFORM_HEIGHT + MathUtils.random(30f, platformSpacing * 0.65f);
            boolean gem = MathUtils.random() < gemProbability;
            coins.add(new CoinData(cx, cy, gem));
        }
        // 15% chance: a power-up capsule mid-gap
        if (MathUtils.random() < 0.15f) {
            float cx = p.gapX + gapWidth / 2f;
            float cy = p.y + Constants.PLATFORM_HEIGHT + platformSpacing * 0.5f;
            capsules.add(new CapsuleData(cx, cy, MathUtils.random(0, 2)));
        }
    }

    private void buildHUD() {
        Label.LabelStyle titleSt = new Label.LabelStyle(game.fontTitle, Color.WHITE);
        Label.LabelStyle smallSt = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_PRIMARY));

        // Distance: top-Y=12, h=36 → libgdxY=806, centered, w=160
        distLabel = new Label("0 m", smallSt);
        distLabel.setPosition((Constants.WORLD_WIDTH - 160f) / 2f, 806f);
        stage.addActor(distLabel);

        // Score: top-Y=48, h=32 → libgdxY=774, centered, w=200
        scoreLabel = new Label("0", titleSt);
        scoreLabel.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 774f);
        stage.addActor(scoreLabel);

        // Pause button: top-Y=12, right@16, 48x48 → libgdxY=794
        TextButton.TextButtonStyle roundSt = UiFactory.makeRoundStyle(game.manager, game.fontSmall);
        TextButton pauseBtn = UiFactory.makeButton("||", roundSt, 48f, 48f);
        pauseBtn.setPosition(Constants.WORLD_WIDTH - 16f - 48f, 794f);
        pauseBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        pauseBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        pauseBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                if (!gameOver) {
                    game.playSound("sounds/sfx/sfx_button_click.ogg");
                    game.setScreen(new PauseScreen(game, BaseGameScreen.this));
                }
            }
        });
        stage.addActor(pauseBtn);
    }

    protected void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int k) {
                if (k == Input.Keys.BACK) { game.setScreen(new MainMenuScreen(game)); return true; }
                return false;
            }
        }));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Update
    // ══════════════════════════════════════════════════════════════════════════

    private void update(float delta) {
        float speed = (activePowerUp == 1 && powerUpTimer > 0)
                ? fallSpeed * Constants.PARACHUTE_SPEED_MULT
                : fallSpeed;

        moveDiver(delta);
        movePlatforms(delta, speed);
        moveCoins(delta, speed);
        moveCapsules(delta, speed);
        tickPowerUp(delta);
        checkCollisions();
        collectCoins();
        collectCapsules();
        updateZoneSpecifics(delta);
        checkZoneTransition();
        advanceScore(delta, speed);
        updateHUDLabels();
    }

    private void moveDiver(float delta) {
        float ax = Gdx.input.getAccelerometerX();
        if (Math.abs(ax) < 0.35f) ax = 0f;
        float vel = MathUtils.clamp(ax * sensitivityScale * 20f,
                -Constants.DIVER_MAX_X_SPEED, Constants.DIVER_MAX_X_SPEED);
        vel += windVelX; // storm-zone wind gust
        diverX = MathUtils.clamp(diverX + vel * delta, HIT_HALF, Constants.WORLD_WIDTH - HIT_HALF);
    }

    private void movePlatforms(float delta, float speed) {
        for (PlatformData p : platforms) {
            if (p.destroyed) continue;
            p.y    += speed * delta;
            p.gapX += p.driftDir * p.driftSpeed * delta;
            if (p.gapX < 10f)                                  { p.gapX = 10f;                                   p.driftDir =  1f; }
            if (p.gapX + gapWidth > Constants.WORLD_WIDTH - 10f) { p.gapX = Constants.WORLD_WIDTH - gapWidth - 10f; p.driftDir = -1f; }
        }
        // Prune off-top
        for (int i = platforms.size - 1; i >= 0; i--) {
            PlatformData p = platforms.get(i);
            if (p.destroyed || p.y > Constants.WORLD_HEIGHT + 10f) platforms.removeIndex(i);
        }
        // Ensure one platform stays below screen at all times
        boolean belowScreen = false;
        for (PlatformData p : platforms) {
            if (!p.destroyed && p.y < 0f) { belowScreen = true; break; }
        }
        if (!belowScreen) {
            float lowestY = 0f;
            for (PlatformData p : platforms) {
                if (!p.destroyed && p.y < lowestY + platformSpacing) lowestY = p.y;
            }
            spawnPlatformAt(Math.min(lowestY - platformSpacing, -Constants.PLATFORM_HEIGHT - 20f));
        }
    }

    private void moveCoins(float delta, float speed) {
        for (CoinData c : coins) {
            if (c.collected) continue;
            c.y += speed * delta;
            // Magnet pull
            if (activePowerUp == 2 && powerUpTimer > 0) {
                float dx = diverX - c.x;
                float dy = DIVER_Y  - c.y;
                float d2 = dx*dx + dy*dy;
                if (d2 < Constants.MAGNET_RADIUS * Constants.MAGNET_RADIUS && d2 > 1f) {
                    float d = (float)Math.sqrt(d2);
                    c.x += (dx/d) * 180f * delta;
                    c.y += (dy/d) * 180f * delta;
                }
            }
        }
        for (int i = coins.size - 1; i >= 0; i--) {
            if (coins.get(i).y > Constants.WORLD_HEIGHT + 10f) coins.removeIndex(i);
        }
    }

    private void moveCapsules(float delta, float speed) {
        for (CapsuleData c : capsules) {
            if (!c.collected) c.y += speed * delta;
        }
        for (int i = capsules.size - 1; i >= 0; i--) {
            if (capsules.get(i).y > Constants.WORLD_HEIGHT + 10f) capsules.removeIndex(i);
        }
    }

    private void tickPowerUp(float delta) {
        if (activePowerUp != 0) {
            powerUpTimer -= delta;
            if (powerUpTimer <= 0) { powerUpTimer = 0; activePowerUp = 0; }
        }
    }

    private void checkCollisions() {
        if (gameOver) return;
        float hl = diverX - HIT_HALF, hr = diverX + HIT_HALF;
        float hb = DIVER_Y - HIT_HALF, ht = DIVER_Y + HIT_HALF;
        for (PlatformData p : platforms) {
            if (p.destroyed) continue;
            float top = p.y + Constants.PLATFORM_HEIGHT;
            if (top < hb || p.y > ht) continue;          // no vertical overlap
            if (hl >= p.gapX && hr <= p.gapX + gapWidth) continue; // inside gap
            // Hit!
            if (activePowerUp == 3 && powerUpTimer > 0) {
                activePowerUp = 0; powerUpTimer = 0;
                game.playSound("sounds/sfx/sfx_hit.ogg");
            } else {
                triggerGameOver();
            }
            return;
        }
    }

    private void collectCoins() {
        float R = DIVER_VISUAL + Constants.COIN_RADIUS;
        float R2 = R * R;
        for (CoinData c : coins) {
            if (c.collected) continue;
            float dx = diverX - c.x, dy = DIVER_Y - c.y;
            if (dx*dx + dy*dy < R2) {
                c.collected = true;
                if (c.isGem) { gemsCollected++; }
                else         { coinsCollected++; }
                game.playSound("sounds/sfx/sfx_coin.ogg");
            }
        }
    }

    private void collectCapsules() {
        float R2 = (DIVER_VISUAL + Constants.CAPSULE_RADIUS) * (DIVER_VISUAL + Constants.CAPSULE_RADIUS);
        for (CapsuleData c : capsules) {
            if (c.collected) continue;
            float dx = diverX - c.x, dy = DIVER_Y - c.y;
            if (dx*dx + dy*dy < R2) {
                c.collected   = true;
                activePowerUp = c.type + 1;
                switch (c.type) {
                    case 0: powerUpTimer = Constants.PARACHUTE_DURATION; break;
                    case 1: powerUpTimer = Constants.MAGNET_DURATION;    break;
                    case 2: powerUpTimer = Constants.SHIELD_DURATION;    break;
                }
                game.playSound("sounds/sfx/sfx_power_up.ogg");
            }
        }
    }

    private void advanceScore(float delta, float speed) {
        distanceFallen += speed * delta / PIXELS_PER_METRE;
        score = (int)(distanceFallen) * Constants.SCORE_PER_METRE
              + coinsCollected * Constants.COIN_VALUE
              + gemsCollected  * Constants.GEM_VALUE;
    }

    private void updateHUDLabels() {
        scoreLabel.setText("" + score);
        distLabel.setText((int)distanceFallen + " m");
    }

    // ── Game over ─────────────────────────────────────────────────────────────

    protected void triggerGameOver() {
        if (gameOver) return;
        gameOver   = true;
        crashTimer = Constants.CRASH_ANIM_DURATION;
        game.playSound("sounds/sfx/sfx_hit.ogg");
        game.playSound("sounds/sfx/sfx_game_over.ogg");
        if (game.vibrationEnabled) {
            try { Gdx.input.vibrate(80); } catch (Exception ignored) {}
        }
    }

    private void updateCrash(float delta) {
        crashTimer -= delta;
        crashAngle += 420f * delta;
        if (crashTimer <= 0 && !transitioning) {
            transitioning = true;
            // GameOverScreen.persistScore() handles leaderboard save
            game.playMusicOnce("sounds/music/music_game_over.ogg");
            game.setScreen(new GameOverScreen(game, score, coinsCollected));
        }
    }

    protected GameState buildGameState() {
        return new GameState(score, distanceFallen, coinsCollected, gemsCollected, zoneType());
    }

    private void saveScore() {
        Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int hi = p.getInteger(Constants.PREF_HIGH_SCORE, 0);
        if (score > hi) p.putInteger(Constants.PREF_HIGH_SCORE, score);
        insertLeaderboard(p, score);
        p.flush();
    }

    private void insertLeaderboard(Preferences p, int newScore) {
        int[]    sc = new int[Constants.LEADERBOARD_SIZE];
        String[] dt = new String[Constants.LEADERBOARD_SIZE];
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            sc[i] = p.getInteger(Constants.PREF_LB_SCORE_PREFIX + i, 0);
            dt[i] = p.getString(Constants.PREF_LB_DATE_PREFIX  + i, "");
        }
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            if (newScore > sc[i]) {
                for (int j = Constants.LEADERBOARD_SIZE - 1; j > i; j--) { sc[j]=sc[j-1]; dt[j]=dt[j-1]; }
                sc[i] = newScore; dt[i] = today;
                break;
            }
        }
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            p.putInteger(Constants.PREF_LB_SCORE_PREFIX + i, sc[i]);
            p.putString( Constants.PREF_LB_DATE_PREFIX  + i, dt[i]);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Draw
    // ══════════════════════════════════════════════════════════════════════════

    private void drawFrame() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Background
        game.batch.setColor(Color.WHITE);
        game.batch.begin();
        game.batch.draw(game.manager.get(bgPath, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        // Game objects
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.setProjectionMatrix(camera.combined);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        drawPlatformsShape();
        drawCoinsShape();
        drawCapsulesShape();
        drawZoneSpecifics();   // subclass, inside Filled block
        drawDiverShape();
        sr.end();

        // Power-up bar overlay
        if (activePowerUp != 0 && powerUpTimer > 0) drawPowerBar();
    }

    private void drawPlatformsShape() {
        Color col = getPlatformColor();
        Color hi  = new Color(Math.min(col.r*1.4f,1f), Math.min(col.g*1.4f,1f), Math.min(col.b*1.4f,1f), 0.85f);
        for (PlatformData p : platforms) {
            if (p.destroyed) continue;
            // left solid
            if (p.gapX > 0) {
                sr.setColor(col);
                sr.rect(0, p.y, p.gapX, Constants.PLATFORM_HEIGHT);
                sr.setColor(hi);
                sr.rect(0, p.y + Constants.PLATFORM_HEIGHT - 4f, p.gapX, 4f);
            }
            // right solid
            float rx = p.gapX + gapWidth;
            float rw = Constants.WORLD_WIDTH - rx;
            if (rw > 0) {
                sr.setColor(col);
                sr.rect(rx, p.y, rw, Constants.PLATFORM_HEIGHT);
                sr.setColor(hi);
                sr.rect(rx, p.y + Constants.PLATFORM_HEIGHT - 4f, rw, 4f);
            }
        }
    }

    private void drawCoinsShape() {
        for (CoinData c : coins) {
            if (c.collected || c.y < -12 || c.y > Constants.WORLD_HEIGHT + 12) continue;
            if (c.isGem) {
                sr.setColor(0.75f, 0.3f, 1f, 0.9f);
                sr.triangle(c.x, c.y + 13f, c.x - 9f, c.y, c.x + 9f, c.y);
                sr.triangle(c.x, c.y - 13f, c.x - 9f, c.y, c.x + 9f, c.y);
            } else {
                sr.setColor(1f, 0.85f, 0.2f, 0.9f);
                sr.circle(c.x, c.y, Constants.COIN_RADIUS, 12);
                sr.setColor(1f, 0.65f, 0.05f, 0.5f);
                sr.circle(c.x, c.y, Constants.COIN_RADIUS * 0.55f, 8);
            }
        }
    }

    private void drawCapsulesShape() {
        for (CapsuleData c : capsules) {
            if (c.collected || c.y < -22 || c.y > Constants.WORLD_HEIGHT + 22) continue;
            switch (c.type) {
                case 0: sr.setColor(0.2f, 0.9f, 0.35f, 0.9f); break; // parachute
                case 1: sr.setColor(0.25f, 0.5f, 1f,   0.9f); break; // magnet
                case 2: sr.setColor(1f,   0.55f, 0.1f, 0.9f); break; // shield
            }
            sr.circle(c.x, c.y, Constants.CAPSULE_RADIUS, 16);
            sr.setColor(1f, 1f, 1f, 0.35f);
            sr.circle(c.x - 5f, c.y + 6f, Constants.CAPSULE_RADIUS * 0.3f, 8);
        }
    }

    private void drawDiverShape() {
        if (gameOver) {
            // Spinning crash
            sr.setColor(1f, 0.3f, 0.2f, 0.9f);
            float growFactor = 1f + (1f - MathUtils.clamp(crashTimer / Constants.CRASH_ANIM_DURATION, 0f, 1f)) * 0.6f;
            sr.circle(diverX, DIVER_Y, DIVER_VISUAL * growFactor, 14);
            sr.setColor(1f, 0.8f, 0f, 0.7f);
            sr.circle(diverX, DIVER_Y, DIVER_VISUAL * growFactor * 0.45f, 10);
            return;
        }
        // Shield aura
        if (activePowerUp == 3 && powerUpTimer > 0) {
            sr.setColor(1f, 0.6f, 0.1f, 0.3f);
            sr.circle(diverX, DIVER_Y, DIVER_VISUAL + 14f, 20);
        }
        // Parachute
        if (activePowerUp == 1 && powerUpTimer > 0) {
            sr.setColor(0.2f, 0.9f, 0.35f, 0.85f);
            sr.triangle(diverX - 28f, DIVER_Y + DIVER_VISUAL + 36f,
                        diverX + 28f, DIVER_Y + DIVER_VISUAL + 36f,
                        diverX,       DIVER_Y + DIVER_VISUAL + 4f);
            sr.setColor(0.6f, 0.6f, 0.6f, 0.7f);
            sr.rectLine(diverX, DIVER_Y + DIVER_VISUAL + 4f, diverX - 20f, DIVER_Y + DIVER_VISUAL + 36f, 2f);
            sr.rectLine(diverX, DIVER_Y + DIVER_VISUAL + 4f, diverX + 20f, DIVER_Y + DIVER_VISUAL + 36f, 2f);
        }
        // Body (sky-blue jumpsuit)
        sr.setColor(0.22f, 0.52f, 0.98f, 0.95f);
        sr.ellipse(diverX - 13f, DIVER_Y - 18f, 26f, 36f, 16);
        // Head
        sr.setColor(0.9f, 0.78f, 0.68f, 1f);
        sr.circle(diverX, DIVER_Y + 22f, 10f, 12);
        // Helmet visor
        sr.setColor(0.4f, 0.7f, 1f, 0.6f);
        sr.ellipse(diverX - 6f, DIVER_Y + 16f, 12f, 8f, 8);
        // Arms
        sr.setColor(0.22f, 0.52f, 0.98f, 0.9f);
        sr.rectLine(diverX - 13f, DIVER_Y + 4f, diverX - 28f, DIVER_Y - 4f, 5f);
        sr.rectLine(diverX + 13f, DIVER_Y + 4f, diverX + 28f, DIVER_Y - 4f, 5f);
        // Legs
        sr.rectLine(diverX - 5f, DIVER_Y - 18f, diverX - 18f, DIVER_Y - 34f, 5f);
        sr.rectLine(diverX + 5f, DIVER_Y - 18f, diverX + 18f, DIVER_Y - 34f, 5f);
    }

    private void drawPowerBar() {
        float maxDur;
        Color barCol;
        switch (activePowerUp) {
            case 1: maxDur = Constants.PARACHUTE_DURATION; barCol = new Color(0.2f,0.9f,0.35f,0.85f); break;
            case 2: maxDur = Constants.MAGNET_DURATION;    barCol = new Color(0.25f,0.5f,1f,0.85f);   break;
            case 3: maxDur = Constants.SHIELD_DURATION;    barCol = new Color(1f,0.55f,0.1f,0.85f);   break;
            default: return;
        }
        float pct  = MathUtils.clamp(powerUpTimer / maxDur, 0f, 1f);
        float bw   = 160f, bh = 14f, bx = 20f, by = 116f;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, 0.5f);  sr.rect(bx, by, bw, bh);
        sr.setColor(barCol);             sr.rect(bx, by, bw * pct, bh);
        sr.end();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Screen interface
    // ══════════════════════════════════════════════════════════════════════════

    @Override
    public void render(float delta) {
        if (!paused) {
            if (!gameOver) update(delta);
            else           updateCrash(delta);
        }
        drawFrame();
        stage.act(delta);   // ALWAYS outside the paused guard
        stage.draw();
    }

    @Override
    public void show() {
        registerInput();    // CRITICAL: re-register after returning from PauseScreen
        game.playMusic("sounds/music/music_gameplay.ogg");
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  { paused = true;  }
    @Override public void resume() { paused = false; }
    @Override public void hide()   {}

    @Override
    public void dispose() {
        stage.dispose();
        sr.dispose();
    }
}
