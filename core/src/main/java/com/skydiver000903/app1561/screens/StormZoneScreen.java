package com.skydiver000903.app1561.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.skydiver000903.app1561.Constants;
import com.skydiver000903.app1561.GameState;
import com.skydiver000903.app1561.MainGame;
import com.skydiver000903.app1561.ZoneType;

/**
 * Zone 2 — Storm (500–1199 m).
 * Wind gusts with lightning-flash warning; crumbling platforms.
 */
public class StormZoneScreen extends BaseGameScreen {

    // Wind state
    private float windCooldown;    // seconds until next gust
    private float windDuration;    // seconds left in current gust
    private float windImpulse;     // signed px/s applied this gust
    private boolean windActive;

    // Lightning flash state
    private float flashTimer;      // > 0 while flash visible
    private boolean flashPending;  // warning phase before gust

    // Crumble proximity threshold (px)
    private static final float CRUMBLE_DIST = 60f;

    public StormZoneScreen(MainGame game, GameState incoming) {
        super(game, incoming);

        bgPath             = "ui/screen_stormzone.png";
        fallSpeed          = Constants.STORM_FALL_SPEED;
        platformDriftSpeed = Constants.STORM_PLATFORM_DRIFT;
        gapWidth           = Constants.STORM_GAP_WIDTH;
        platformSpacing    = Constants.STORM_PLATFORM_SPACING;
        coinsMin           = Constants.STORM_COINS_MIN;
        coinsMax           = Constants.STORM_COINS_MAX;

        initGame();
    }

    @Override protected Color  getPlatformColor() { return new Color(0.22f, 0.12f, 0.38f, 0.92f); }
    @Override protected ZoneType zoneType()       { return ZoneType.STORM; }

    @Override
    protected void initZoneSpecifics() {
        windCooldown = MathUtils.random(2f, 4f);
        windActive   = false;
        flashTimer   = 0f;
        flashPending = false;
    }

    @Override
    protected void updateZoneSpecifics(float delta) {
        updateWind(delta);
        updateCrumble(delta);
    }

    private void updateWind(float delta) {
        if (windActive) {
            // Gust in progress
            windVelX     = windImpulse;      // applied each frame in BaseGameScreen.moveDiver
            windDuration -= delta;
            if (windDuration <= 0f) {
                windVelX     = 0f;
                windActive   = false;
                windCooldown = MathUtils.random(2.5f, 5f);
            }
        } else {
            windCooldown -= delta;
            // Lightning warning just before gust
            if (windCooldown <= Constants.LIGHTNING_WARNING_TIME && !flashPending) {
                flashPending = true;
                flashTimer   = Constants.LIGHTNING_WARNING_TIME;
                game.playSound("sounds/sfx/sfx_hit.ogg", 0.3f);
            }
            if (flashTimer > 0) flashTimer -= delta;

            if (windCooldown <= 0f) {
                // Trigger gust
                windActive    = true;
                flashPending  = false;
                flashTimer    = 0f;
                windDuration  = Constants.WIND_DURATION;
                windImpulse   = (MathUtils.randomBoolean() ? 1f : -1f) * Constants.WIND_IMPULSE_X;
                game.playSound("sounds/sfx/sfx_hit.ogg", 0.2f);
            }
        }
    }

    private void updateCrumble(float delta) {
        for (PlatformData p : platforms) {
            if (p.destroyed) continue;
            float platTop  = p.y + Constants.PLATFORM_HEIGHT;
            float diverBot = DIVER_Y - HIT_HALF;
            // Proximity: diver bottom is within CRUMBLE_DIST above platform top
            if (platTop < diverBot && diverBot - platTop < CRUMBLE_DIST) {
                p.crumbling = true;
            }
            if (p.crumbling) {
                p.crumbleTimer -= delta;
                if (p.crumbleTimer <= 0f) p.destroyed = true;
            }
        }
    }

    /** Called inside an active ShapeRenderer.begin(Filled) block. */
    @Override
    protected void drawZoneSpecifics() {
        // Lightning flash overlay
        if (flashTimer > 0f || (windActive && windDuration > windDuration * 0.7f)) {
            float alpha = flashTimer > 0f ? (flashTimer / Constants.LIGHTNING_WARNING_TIME) * 0.5f : 0f;
            sr.setColor(0.8f, 0.9f, 1f, alpha);
            sr.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        }
        // Draw crumbling platform cracks (darker overlay on crumbling platforms)
        for (PlatformData p : platforms) {
            if (!p.crumbling || p.destroyed) continue;
            float progress = 1f - MathUtils.clamp(p.crumbleTimer / Constants.STORM_CRUMBLE_TIME, 0f, 1f);
            sr.setColor(0.6f, 0.1f, 0.1f, progress * 0.6f);
            // Draw crack lines as thin rectangles
            float midX = p.gapX / 2f;
            sr.rect(midX - 1f, p.y, 2f, Constants.PLATFORM_HEIGHT);
            float rx = p.gapX + gapWidth;
            float rw = Constants.WORLD_WIDTH - rx;
            if (rw > 0) sr.rect(rx + rw / 2f - 1f, p.y, 2f, Constants.PLATFORM_HEIGHT);
        }
    }

    @Override
    protected void checkZoneTransition() {
        if (!transitioning && distanceFallen >= Constants.ZONE2_END_DEPTH) {
            transitioning = true;
            game.playSound("sounds/sfx/sfx_level_complete.ogg");
            game.setScreen(new ZoneInfoScreen(game, 2, buildGameState()));
        }
    }
}
