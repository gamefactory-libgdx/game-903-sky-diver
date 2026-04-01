package com.skydiver000903.app1561.screens;

import com.badlogic.gdx.graphics.Color;
import com.skydiver000903.app1561.Constants;
import com.skydiver000903.app1561.GameState;
import com.skydiver000903.app1561.MainGame;
import com.skydiver000903.app1561.ZoneType;

/**
 * Zone 1 — Clouds (0–499 m).
 * Clear sky, wide gaps, gentle drift. No special hazards.
 */
public class CloudZoneScreen extends BaseGameScreen {

    public CloudZoneScreen(MainGame game, GameState incoming) {
        super(game, incoming);

        // Zone parameters
        bgPath             = "ui/screen_cloudzone.png";
        fallSpeed          = Constants.CLOUD_FALL_SPEED;
        platformDriftSpeed = Constants.CLOUD_PLATFORM_DRIFT;
        gapWidth           = Constants.CLOUD_GAP_WIDTH;
        platformSpacing    = Constants.CLOUD_PLATFORM_SPACING;
        coinsMin           = Constants.CLOUD_COINS_MIN;
        coinsMax           = Constants.CLOUD_COINS_MAX;

        initGame(); // call AFTER setting all zone params
    }

    // ── Zone interface ────────────────────────────────────────────────────────

    @Override
    protected Color getPlatformColor() {
        // Soft white-blue cloud slab
        return new Color(0.85f, 0.92f, 1f, 0.9f);
    }

    @Override protected ZoneType zoneType() { return ZoneType.CLOUD; }
    @Override protected void initZoneSpecifics() { /* nothing special */ }
    @Override protected void updateZoneSpecifics(float delta) { /* nothing special */ }
    @Override protected void drawZoneSpecifics() { /* nothing special */ }

    @Override
    protected void checkZoneTransition() {
        if (!transitioning && distanceFallen >= Constants.ZONE1_END_DEPTH) {
            transitioning = true;
            game.playSound("sounds/sfx/sfx_level_complete.ogg");
            game.setScreen(new ZoneInfoScreen(game, 1, buildGameState()));
        }
    }
}
