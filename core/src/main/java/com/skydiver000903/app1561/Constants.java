package com.skydiver000903.app1561;

public class Constants {

    // ── Viewport ────────────────────────────────────────────────────────────
    public static final float WORLD_WIDTH  = 480f;
    public static final float WORLD_HEIGHT = 854f;

    // ── Diver ────────────────────────────────────────────────────────────────
    public static final int   DIVER_WIDTH             = 64;
    public static final int   DIVER_HEIGHT            = 64;
    public static final float TILT_DEAD_ZONE_DEGREES  = 2.0f;
    public static final float TILT_SENSITIVITY_MIN    = 0.5f;
    public static final float TILT_SENSITIVITY_MAX    = 2.5f;
    public static final float TILT_SENSITIVITY_STEP   = 0.5f;
    public static final float DIVER_MAX_X_SPEED       = 300f;

    // ── Zones ────────────────────────────────────────────────────────────────
    public static final float ZONE1_END_DEPTH         = 500f;
    public static final float ZONE2_END_DEPTH         = 1200f;

    // ── Zone 1 — Cloud ───────────────────────────────────────────────────────
    public static final float CLOUD_FALL_SPEED        = 200f;
    public static final float CLOUD_PLATFORM_DRIFT    = 80f;
    public static final float CLOUD_GAP_WIDTH         = 160f;
    public static final float CLOUD_PLATFORM_SPACING  = 280f;
    public static final int   CLOUD_COINS_MIN         = 3;
    public static final int   CLOUD_COINS_MAX         = 5;
    public static final float CLOUD_SPEED_MULT        = 1.0f;

    // ── Zone 2 — Storm ───────────────────────────────────────────────────────
    public static final float STORM_FALL_SPEED        = 280f;
    public static final float STORM_PLATFORM_DRIFT    = 130f;
    public static final float STORM_GAP_WIDTH         = 140f;
    public static final float STORM_PLATFORM_SPACING  = 240f;
    public static final int   STORM_COINS_MIN         = 4;
    public static final int   STORM_COINS_MAX         = 6;
    public static final float STORM_SPEED_MULT        = 1.4f;
    public static final float STORM_CRUMBLE_TIME      = 1.5f;
    public static final float WIND_IMPULSE_X          = 15f;
    public static final float WIND_DURATION           = 0.4f;
    public static final float LIGHTNING_WARNING_TIME  = 0.1f;

    // ── Zone 3 — Underground ─────────────────────────────────────────────────
    public static final float UNDER_FALL_SPEED_BASE   = 360f;
    public static final float UNDER_FALL_SPEED_SCALE  = 10f;
    public static final float UNDER_PLATFORM_DRIFT    = 180f;
    public static final float UNDER_GAP_WIDTH_BASE    = 120f;
    public static final float UNDER_GAP_WIDTH_SCALE   = 4f;
    public static final float UNDER_GAP_WIDTH_MIN     = 80f;
    public static final float UNDER_PLATFORM_SPACING  = 200f;
    public static final float UNDER_SCALE_INTERVAL    = 200f;
    public static final int   UNDER_COINS_MIN         = 5;
    public static final int   UNDER_COINS_MAX         = 7;
    public static final float UNDER_SPEED_MULT        = 1.8f;

    // ── Collectables ─────────────────────────────────────────────────────────
    public static final int   COIN_VALUE              = 10;
    public static final int   GEM_VALUE               = 50;
    public static final float COIN_RADIUS             = 12f;
    public static final float GEM_RADIUS              = 12f;
    public static final float CAPSULE_RADIUS          = 20f;
    public static final float ROCK_SMALL_SIZE         = 20f;
    public static final float ROCK_LARGE_SIZE         = 40f;

    // ── Power-Ups ────────────────────────────────────────────────────────────
    public static final float PARACHUTE_DURATION      = 5f;
    public static final float PARACHUTE_SPEED_MULT    = 0.5f;
    public static final float MAGNET_DURATION         = 8f;
    public static final float MAGNET_RADIUS           = 200f;
    public static final float SHIELD_DURATION         = 10f;

    // ── Scoring ──────────────────────────────────────────────────────────────
    public static final int   SCORE_PER_METRE         = 1;

    // ── UI / Timings ─────────────────────────────────────────────────────────
    public static final float ZONE_INFO_DISPLAY_TIME  = 2.5f;
    public static final float CRASH_ANIM_DURATION     = 0.8f;

    // ── Coin-collect animation ────────────────────────────────────────────────
    public static final int   COIN_COLLECT_FRAMES     = 5;
    public static final int   COIN_COLLECT_FRAME_W    = 32;
    public static final int   COIN_COLLECT_FRAME_H    = 32;

    // ── Shield-break animation ────────────────────────────────────────────────
    public static final int   SHIELD_BREAK_FRAMES     = 4;
    public static final int   SHIELD_BREAK_FRAME_W    = 96;
    public static final int   SHIELD_BREAK_FRAME_H    = 96;

    // ── Platform dimensions ───────────────────────────────────────────────────
    public static final int   PLATFORM_HEIGHT         = 40;
    public static final int   PLATFORM_FULL_WIDTH     = 480;

    // ── Leaderboard ───────────────────────────────────────────────────────────
    public static final int   LEADERBOARD_SIZE        = 10;

    // ── Tilt sensitivity default ──────────────────────────────────────────────
    public static final int   TILT_SENSITIVITY_DEFAULT = 3;

    // ── Colour palette ────────────────────────────────────────────────────────
    public static final String COLOR_PRIMARY = "#4FC3F7";   // sky blue
    public static final String COLOR_ACCENT  = "#FF7043";   // warm orange
    public static final String COLOR_BG      = "#0A1628";   // deep navy

    // ── SharedPreferences ─────────────────────────────────────────────────────
    public static final String PREFS_NAME             = "SkyDiverPrefs";
    public static final String PREF_HIGH_SCORE        = "highScore";
    public static final String PREF_MUSIC             = "musicEnabled";
    public static final String PREF_SFX               = "sfxEnabled";
    public static final String PREF_MUSIC_VOLUME      = "musicVolume";
    public static final String PREF_SFX_VOLUME        = "sfxVolume";
    public static final String PREF_TILT_SENSITIVITY  = "tiltSensitivity";
    public static final String PREF_VIBRATION         = "vibrationEnabled";
    public static final String PREF_TUTORIAL_SEEN     = "tutorialSeen";
    public static final String PREF_TOTAL_COINS       = "totalCoinsEver";
    public static final String PREF_GAMES_PLAYED      = "gamesPlayed";
    public static final String PREF_LB_SCORE_PREFIX   = "leaderboard_score_";
    public static final String PREF_LB_DATE_PREFIX    = "leaderboard_date_";
}
