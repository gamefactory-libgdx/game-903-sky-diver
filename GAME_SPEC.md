```markdown
# GAME_SPEC.md — Sky Diver

---

## 1. Game Identity

| Field | Value |
|-------|-------|
| Title | Sky Diver |
| Java package | `com.factory.template` |
| Main class | `MainGame extends Game` |
| Summary | Endless-faller: tilt to steer diver through platform gaps across three atmospheric zones (Clouds → Storm → Underground). Score = distance + coins + gems. |
| Orientation | Portrait only |
| Target API | Android 24+ |
| Viewport | `FitViewport(540, 960)` logical units |

---

## 2. Screen Inventory

| # | Java Class | Purpose | Transitions |
|---|-----------|---------|------------|
| 1 | `MainMenuScreen` | Entry point; logo, play, settings, leaderboard, power-ups, best score | → `TutorialScreen` (first launch) or `ZoneInfoScreen` (PLAY); → `SettingsScreen`; → `LeaderboardScreen`; → `PowerUpScreen` |
| 2 | `TutorialScreen` | First-launch tilt tutorial overlay; tap to dismiss | → `MainMenuScreen`; skipped if `tutorialSeen=true` |
| 3 | `ZoneInfoScreen` | 2.5 s transition card between zones; shows zone name, description, depth milestone | → `CloudZoneScreen` / `StormZoneScreen` / `UndergroundScreen` depending on `zoneIndex`; tap skips timer |
| 4 | `CloudZoneScreen` | Gameplay Zone 1 (0–499 m); cloud theme | → `ZoneInfoScreen` at 500 m; → `GameOverScreen` on collision |
| 5 | `StormZoneScreen` | Gameplay Zone 2 (500–1199 m); storm theme | → `ZoneInfoScreen` at 1200 m; → `GameOverScreen` on collision |
| 6 | `UndergroundScreen` | Gameplay Zone 3 (1200 m+, infinite); cave theme | → `GameOverScreen` on collision |
| 7 | `PowerUpScreen` | Info grid for 3 power-ups; no unlock gate v1.0 | → `MainMenuScreen` (BACK) |
| 8 | `GameOverScreen` | Run summary: score, best score, coins; crash animation | → `ZoneInfoScreen` (RESTART); → `MainMenuScreen` (MENU) |
| 9 | `LeaderboardScreen` | Scrollable local top-10 scores with rank, score, date; CLEAR button | → `MainMenuScreen` (BACK) |
| 10 | `SettingsScreen` | Music vol, SFX vol, tilt sensitivity, vibration toggle; auto-saves on BACK | → `MainMenuScreen` (BACK) |

---

## 3. Screen Flow

```
App Launch
    │
    ├─[tutorialSeen=false]──► TutorialScreen ──(tap)──► MainMenuScreen
    └─[tutorialSeen=true]───► MainMenuScreen
                                  │
              ┌───────────────────┼───────────────────┐
              ▼                   ▼                   ▼
        SettingsScreen    LeaderboardScreen      PowerUpScreen
              └───────────────────┴───────────────────┘
                                  │ (all → back → MainMenu)
                                  │
                              PLAY tapped
                                  │
                                  ▼
                    ZoneInfoScreen(zone=0, "Zone 1 – Clouds", 0 m)
                                  │
                                  ▼
                          CloudZoneScreen
                          │            │
                   (collision)    (depth ≥ 500 m)
                          │            │
                          │            ▼
                          │  ZoneInfoScreen(zone=1, "Zone 2 – Storm", 500 m)
                          │            │
                          │            ▼
                          │    StormZoneScreen
                          │    │           │
                          │ (collision) (depth ≥ 1200 m)
                          │    │           │
                          │    │           ▼
                          │    │ ZoneInfoScreen(zone=2, "Zone 3 – Underground", 1200 m)
                          │    │           │
                          │    │           ▼
                          │    │   UndergroundScreen
                          │    │           │ (collision)
                          ▼    ▼           ▼
                         GameOverScreen
                         │           │
                      RESTART       MENU
                         │           │
                         ▼           ▼
             ZoneInfoScreen(zone=0) MainMenuScreen
```

---

## 4. Game Objects

### 4.1 `Diver`
```
fields:
  float x, y                  // logical position (centre)
  float velocityX, velocityY  // px/s in logical units
  float width = 64, height = 64
  Rectangle bounds            // AABB for platform collision (top-edge only)
  DiverState state            // IDLE, LEFT, RIGHT, PARACHUTE, SHIELD, CRASH
  boolean hasShield
  ActivePowerUp activePowerUp // null or PARACHUTE | MAGNET | SHIELD
  float powerUpTimer          // seconds remaining
  int coinsCollected
  int gemsCollected

methods:
  void update(float delta, float tiltX, int sensitivity)
  void applyWindGust(float impulseX)
  void activatePowerUp(PowerUpType type)
  void draw(SpriteBatch batch)
  boolean collidesPlatformTop(Platform p)  // AABB top-edge check
  boolean overlapsCircle(float cx, float cy, float radius)  // collectables
```

### 4.2 `Platform`
```
fields:
  float x, y           // left edge, bottom edge
  float width          // full slab width = WORLD_WIDTH (540)
  float height = 40
  float driftSpeed     // px/s; signed (+ = right, - = left)
  float gapX           // left edge of gap
  float gapWidth       // zone-dependent constant
  boolean crumbling    // Storm zone flag
  float crumbleTimer   // 1.5 s contact-proximity countdown
  ZoneType zone
  Rectangle leftRect, rightRect  // two AABB halves around gap

methods:
  void update(float delta, float scrollSpeed)
  void draw(SpriteBatch batch)
  boolean isOffscreen()  // y > WORLD_HEIGHT
  void reset()           // Pool<Platform> recycle
```

### 4.3 `Coin`
```
fields:
  float x, y
  float radius = 12    // collision circle
  boolean collected
  int value = 10

methods:
  void draw(SpriteBatch batch)
  void reset()
```

### 4.4 `Gem`  *(Underground only)*
```
extends: Coin logic
fields:
  int value = 50
  TextureRegion texture  // gem.png
```

### 4.5 `PowerUpCapsule`
```
fields:
  float x, y
  float radius = 20
  PowerUpType type       // PARACHUTE | MAGNET | SHIELD
  boolean collected

methods:
  void draw(SpriteBatch batch)
  void reset()
```

### 4.6 `FallingRock`  *(Underground only)*
```
fields:
  float x, y
  float size             // 20 or 40 (small/large)
  float velocityY        // downward speed
  boolean active

methods:
  void update(float delta)
  void draw(SpriteBatch batch)
  void reset()
```

### 4.7 `WindGust`  *(Storm only)*
```
fields:
  float impulseX         // ±15 px/s
  float duration = 0.4f
  float timer
  boolean active

methods:
  void trigger(float impulseX)
  void update(float delta, Diver diver)
```

### 4.8 `LightningFlash`  *(Storm only)*
```
fields:
  boolean flashing
  float flashTimer       // 0.1 s warning
  float cooldownTimer    // random interval between flashes

methods:
  void update(float delta)
  void draw(SpriteBatch batch)  // stretches lightning_flash.png over screen
```

### 4.9 `GameState`  *(shared data carrier between gameplay screens)*
```
fields:
  int score
  float distanceFallen   // metres
  int coinsCollected
  int gemsCollected
  ZoneType currentZone
  boolean newHighScore
```

---

## 5. Asset Filenames

### Characters / Objects
```
sprites/character/diver_idle.png
sprites/character/diver_left.png
sprites/character/diver_right.png
sprites/character/diver_crash.png
sprites/character/diver_parachute.png
sprites/character/diver_shield.png
sprites/object/coin.png
sprites/object/gem.png
sprites/object/capsule_parachute.png
sprites/object/capsule_magnet.png
sprites/object/capsule_shield.png
sprites/object/rock_small.png
sprites/object/rock_large.png
```

### Tilesets / Platforms
```
sprites/tileset/platform_cloud.png
sprites/tileset/platform_storm.png
sprites/tileset/platform_underground.png
```

### Backgrounds
```
backgrounds/game/bg_cloud.png
backgrounds/game/bg_storm.png
backgrounds/game/bg_underground.png
backgrounds/menu/bg_menu.png
```

### UI
```
sprites/ui/logo.png
sprites/ui/btn_play.png
sprites/ui/btn_restart.png
sprites/ui/btn_menu.png
sprites/ui/btn_back.png
sprites/ui/icon_settings.png
sprites/ui/icon_trophy.png
sprites/ui/icon_powerup.png
sprites/ui/hud_bar_bg.png
sprites/ui/hud_bar_fill.png
sprites/ui/panel_gameover.png
sprites/ui/zone_cloud_icon.png
sprites/ui/zone_storm_icon.png
sprites/ui/zone_underground_icon.png
sprites/ui/new_record_banner.png
sprites/ui/phone_tilt.png
```

### Effects
```
sprites/effect/lightning_flash.png
sprites/effect/magnet_ring.png
sprites/effect/coin_collect.png        // 5-frame strip, 32×32 px per frame
sprites/effect/shield_break.png        // 4-frame strip, 96×96 px per frame
```

### Sounds
```
sounds/music_menu.ogg
sounds/music_clouds.ogg
sounds/music_storm.ogg
sounds/music_underground.ogg
sounds/sfx_coin.ogg
sounds/sfx_gem.ogg
sounds/sfx_powerup.ogg
sounds/sfx_shield_break.ogg
sounds/sfx_crash.ogg
sounds/sfx_wind.ogg
sounds/sfx_thunder.ogg
sounds/sfx_btn.ogg
sounds/sfx_zone_change.ogg
```

### Fonts
```
fonts/font1.ttf          // primary display: score, titles
fonts/font2.ttf          // secondary UI: labels, descriptions
fonts/Roboto-Regular.ttf // fallback body text
```

---

## 6. Constants (`Constants.java`)

```java
// Viewport
int   WORLD_WIDTH            = 540;
int   WORLD_HEIGHT           = 960;

// Diver
int   DIVER_WIDTH            = 64;
int   DIVER_HEIGHT           = 64;
float TILT_DEAD_ZONE_DEGREES = 2.0f;
float TILT_SENSITIVITY_MIN   = 0.5f;   // sensitivity level 1
float TILT_SENSITIVITY_MAX   = 2.5f;   // sensitivity level 5
float TILT_SENSITIVITY_STEP  = 0.5f;
float DIVER_MAX_X_SPEED      = 300f;   // px/s cap

// Zones
float ZONE1_END_DEPTH        = 500f;   // metres
float ZONE2_END_DEPTH        = 1200f;

// Zone 1 — Cloud
float CLOUD_FALL_SPEED       = 200f;   // px/s
float CLOUD_PLATFORM_DRIFT   = 80f;   // ±px/s
float CLOUD_GAP_WIDTH        = 160f;
float CLOUD_PLATFORM_SPACING = 280f;  // px between platform spawns
int   CLOUD_COINS_MIN        = 3;
int   CLOUD_COINS_MAX        = 5;
float CLOUD_SPEED_MULT       = 1.0f;

// Zone 2 — Storm
float STORM_FALL_SPEED       = 280f;
float STORM_PLATFORM_DRIFT   = 130f;
float STORM_GAP_WIDTH        = 140f;
float STORM_PLATFORM_SPACING = 240f;
int   STORM_COINS_MIN        = 4;
int   STORM_COINS_MAX        = 6;
float STORM_SPEED_MULT       = 1.4f;
float STORM_CRUMBLE_TIME     = 1.5f;  // seconds until crumbling platform breaks
float WIND_IMPULSE_X         = 15f;   // px/s
float WIND_DURATION          = 0.4f;  // seconds
float LIGHTNING_WARNING_TIME = 0.1f;  // seconds before gust

// Zone 3 — Underground
float UNDER_FALL_SPEED_BASE  = 360f;
float UNDER_FALL_SPEED_SCALE = 10f;   // px/s added per 200 m past 1200 m
float UNDER_PLATFORM_DRIFT   = 180f;
float UNDER_GAP_WIDTH_BASE   = 120f;
float UNDER_GAP_WIDTH_SCALE  = 4f;    // px removed per 200 m past 1200 m
float UNDER_GAP_WIDTH_MIN    = 80f;
float UNDER_PLATFORM_SPACING = 200f;
float UNDER_SCALE_INTERVAL   = 200f;  // metres between difficulty steps
int   UNDER_COINS_MIN        = 5;
int   UNDER_COINS_MAX        = 7;
float UNDER_SPEED_MULT       = 1.8f;

// Collectables
int   COIN_VALUE             = 10;
int   GEM_VALUE              = 50;
float COIN_RADIUS            = 12f;
float GEM_RADIUS             = 12f;
float CAPSULE_RADIUS         = 20f;
float ROCK_SMALL_SIZE        = 20f;
float ROCK_LARGE_SIZE        = 40f;

// Power-Ups
float PARACHUTE_DURATION     = 5f;
float PARACHUTE_SPEED_MULT   = 0.5f;
float MAGNET_DURATION        = 8f;
float MAGNET_RADIUS          = 200f;
float SHIELD_DURATION        = 10f;

// Scoring
int   SCORE_PER_METRE        = 1;

// UI / Timings
float ZONE_INFO_DISPLAY_TIME = 2.5f;   // seconds; tap skips
float CRASH_ANIM_DURATION    = 0.8f;

// Coin-collect animation
int   COIN_COLLECT_FRAMES    = 5;
int   COIN_COLLECT_FRAME_W   = 32;
int   COIN_COLLECT_FRAME_H   = 32;

// Shield-break animation
int   SHIELD_BREAK_FRAMES    = 4;
int   SHIELD_BREAK_FRAME_W   = 96;
int   SHIELD_BREAK_FRAME_H   = 96;

// Platform dimensions
int   PLATFORM_HEIGHT        = 40;
int   PLATFORM_FULL_WIDTH    = 540;   // = WORLD_WIDTH

// Leaderboard
int   LEADERBOARD_SIZE       = 10;

// Tilt sensitivity default
int   TILT_SENSITIVITY_DEFAULT = 3;
```

---

## 7. Data Persistence

Preference file name: `"SkyDiverPrefs"`

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `highScore` | `int` | `0` | All-time best score |
| `leaderboard_score_0` … `leaderboard_score_9` | `int` | `0` | Top-10 scores (10 keys) |
| `leaderboard_date_0` … `leaderboard_date_9` | `String` | `""` | Date strings for top-10 (10 keys) |
| `musicVolume` | `float` | `1.0` | 0.0–1.0 |
| `sfxVolume` | `float` | `1.0` | 0.0–1.0 |
| `tiltSensitivity` | `int` | `3` | 1–5 |
| `vibrationEnabled` | `boolean` | `true` | Vibration on/off |
| `tutorialSeen` | `boolean` | `false` | Skip tutorial overlay after first run |
| `totalCoinsEver` | `int` | `0` | Lifetime coins (future use) |
| `gamesPlayed` | `int` | `0` | Lifetime run count (future use) |

---

## 8. Out of Scope (v1.0)

- Online / cloud leaderboards
- Achievement system
- Character skins / cosmetics shop
- Ad integration
- In-app purchases (IAP)
- Haptic feedback beyond simple vibration toggle
- Tablet-specific layouts
- Localisation (English only)
- Google Play Games Services / Game Center
- Replays or ghost runs
- Procedurally generated music
- A fourth or deeper zone
- Loading screen (instant asset load assumed)
- Box2D physics (manual integration only)
```