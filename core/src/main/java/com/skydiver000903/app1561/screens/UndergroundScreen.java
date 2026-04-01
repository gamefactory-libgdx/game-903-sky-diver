package com.skydiver000903.app1561.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.skydiver000903.app1561.Constants;
import com.skydiver000903.app1561.GameState;
import com.skydiver000903.app1561.MainGame;
import com.skydiver000903.app1561.ZoneType;

/**
 * Zone 3 — Underground (1200 m+, infinite).
 * Falling rocks, gem collectibles; speed and gap difficulty scale over time.
 */
public class UndergroundScreen extends BaseGameScreen {

    // ── Rock data ─────────────────────────────────────────────────────────────
    private static class RockData {
        float x, y, size, vy;
        boolean destroyed;
        RockData(float x, float y, float size) {
            this.x = x; this.y = y; this.size = size;
            this.vy = MathUtils.random(180f, 320f); // fall speed (downward)
        }
    }

    private final com.badlogic.gdx.utils.Array<RockData> rocks =
            new com.badlogic.gdx.utils.Array<>();

    private float rockSpawnTimer;
    private float rockSpawnInterval = 1.8f;  // seconds between rock spawns

    // ── Difficulty ────────────────────────────────────────────────────────────
    private float lastScaledDepth;  // last depth milestone where we scaled up

    public UndergroundScreen(MainGame game, GameState incoming) {
        super(game, incoming);

        bgPath             = "ui/screen_underground.png";
        fallSpeed          = Constants.UNDER_FALL_SPEED_BASE;
        platformDriftSpeed = Constants.UNDER_PLATFORM_DRIFT;
        gapWidth           = Constants.UNDER_GAP_WIDTH_BASE;
        platformSpacing    = Constants.UNDER_PLATFORM_SPACING;
        coinsMin           = Constants.UNDER_COINS_MIN;
        coinsMax           = Constants.UNDER_COINS_MAX;
        gemProbability     = 0.20f; // 20% of coins spawn as gems

        initGame();
    }

    @Override protected Color  getPlatformColor() { return new Color(0.32f, 0.22f, 0.14f, 0.92f); }
    @Override protected ZoneType zoneType()       { return ZoneType.UNDERGROUND; }

    @Override
    protected void initZoneSpecifics() {
        rockSpawnTimer  = rockSpawnInterval;
        lastScaledDepth = Constants.ZONE2_END_DEPTH; // start scaling from here
        // gemProbability already set in constructor so coins spawned during fillPlatforms are correct
    }

    @Override
    protected void updateZoneSpecifics(float delta) {
        scaleDifficulty();
        updateRocks(delta);
        checkRockCollisions();
    }

    private void scaleDifficulty() {
        float excess = distanceFallen - Constants.ZONE2_END_DEPTH;
        if (excess < 0) return;

        int steps = (int)(excess / Constants.UNDER_SCALE_INTERVAL);
        float target = steps * Constants.UNDER_SCALE_INTERVAL + Constants.ZONE2_END_DEPTH;
        if (target > lastScaledDepth) {
            lastScaledDepth = target;
            fallSpeed += Constants.UNDER_FALL_SPEED_SCALE;
            gapWidth   = Math.max(Constants.UNDER_GAP_WIDTH_MIN,
                                  gapWidth - Constants.UNDER_GAP_WIDTH_SCALE);
            // Shorten rock spawn interval slightly
            rockSpawnInterval = Math.max(0.8f, rockSpawnInterval - 0.05f);
        }
    }

    private void updateRocks(float delta) {
        rockSpawnTimer -= delta;
        if (rockSpawnTimer <= 0f) {
            rockSpawnTimer = rockSpawnInterval;
            spawnRock();
        }
        for (RockData r : rocks) {
            if (!r.destroyed) r.y -= r.vy * delta;  // fall downward
        }
        // Remove rocks below screen
        for (int i = rocks.size - 1; i >= 0; i--) {
            if (rocks.get(i).y < -60f) rocks.removeIndex(i);
        }
    }

    private void spawnRock() {
        boolean large = MathUtils.random() < 0.3f;
        float size = large ? Constants.ROCK_LARGE_SIZE : Constants.ROCK_SMALL_SIZE;
        float rx = MathUtils.random(size, Constants.WORLD_WIDTH - size);
        rocks.add(new RockData(rx, Constants.WORLD_HEIGHT + size, size));
    }

    private void checkRockCollisions() {
        if (gameOver) return;
        float R = HIT_HALF * 0.8f; // slightly forgiving rock hitbox
        for (RockData r : rocks) {
            if (r.destroyed) continue;
            float dx = diverX - r.x;
            float dy = DIVER_Y - r.y;
            float minDist = R + r.size * 0.5f;
            if (dx*dx + dy*dy < minDist * minDist) {
                r.destroyed = true;
                triggerGameOver();
                return;
            }
        }
    }

    /** Called inside an active ShapeRenderer.begin(Filled) block. */
    @Override
    protected void drawZoneSpecifics() {
        // Draw rocks
        for (RockData r : rocks) {
            if (r.destroyed || r.y < -r.size || r.y > Constants.WORLD_HEIGHT + r.size) continue;
            // Rock body
            sr.setColor(0.45f, 0.40f, 0.36f, 0.92f);
            sr.circle(r.x, r.y, r.size * 0.5f, 10);
            // Rock highlight
            sr.setColor(0.62f, 0.58f, 0.52f, 0.6f);
            sr.circle(r.x - r.size * 0.15f, r.y + r.size * 0.15f, r.size * 0.18f, 6);
        }

        // Draw bioluminescent ambient glow at bottom edge
        sr.setColor(0.1f, 0.6f, 0.35f, 0.08f);
        sr.rect(0, 0, Constants.WORLD_WIDTH, 80f);

        // Amber lava glow hint at very bottom
        sr.setColor(1f, 0.42f, 0f, 0.06f);
        sr.rect(0, 0, Constants.WORLD_WIDTH, 30f);
    }

    /** Zone 3 is infinite — no zone transition, only game over. */
    @Override
    protected void checkZoneTransition() { /* intentionally empty */ }
}
