```markdown
# GDD — Sky Diver
**Genre:** Endless-Faller · **Platform:** Android · **Engine:** LibGDX  
**Date:** 2026-04-01 · **Version:** 1.0

---

## 1. Overview

The player controls a sky diver falling downward through an infinite vertical world.  
Tilting the device left/right steers the diver through gaps in horizontally-moving platforms.  
The world is divided into three atmosphere layers that appear in fixed order: **Clouds → Storm → Underground**.  
Each layer introduces new hazards and visual themes. The run ends when the diver collides with a platform.  
Score = total distance fallen (metres). The goal is to beat the high score.

---

## 2. Screen List

| # | Screen | Purpose |
|---|--------|---------|
| 1 | `MainMenuScreen` | Entry point — play, settings, leaderboard |
| 2 | `TutorialScreen` | First-launch tilt tutorial overlay |
| 3 | `ZoneInfoScreen` | Transition card shown when entering a new zone |
| 4 | `CloudZoneScreen` | Gameplay — Zone 1: Clouds |
| 5 | `StormZoneScreen` | Gameplay — Zone 2: Storm |
| 6 | `UndergroundScreen` | Gameplay — Zone 3: Underground |
| 7 | `PowerUpScreen` | Power-up inventory / unlock info (accessed from menu) |
| 8 | `GameOverScreen` | Run summary, score, restart |
| 9 | `LeaderboardScreen` | Local top-10 high scores |
| 10 | `SettingsScreen` | Music, SFX, tilt sensitivity, vibration toggle |

---

## 3. Screen Flow

```
App Launch
    │
    ▼
[TutorialScreen] ──(seen before)──► skip
    │
    ▼
[MainMenuScreen]
    ├──► [SettingsScreen] ──► back ──► MainMenuScreen
    ├──► [LeaderboardScreen] ──► back ──► MainMenuScreen
    ├──► [PowerUpScreen] ──► back ──► MainMenuScreen
    └──► TAP PLAY
            │
            ▼
        [ZoneInfoScreen: "Zone 1 – Clouds"]
            │
            ▼
        [CloudZoneScreen] ──(reach 500 m)──► [ZoneInfoScreen: "Zone 2 – Storm"]
            │                                        │
            │ (hit platform)                         ▼
            │                               [StormZoneScreen] ──(reach 1200 m)──► [ZoneInfoScreen: "Zone 3 – Underground"]
            │                                        │                                      │
            │                                        │ (hit platform)                       ▼
            │                                        │                             [UndergroundScreen]
            │                                        │                                      │ (hit platform / no end)
            ▼                                        ▼                                      ▼
        [GameOverScreen] ◄──────────────────────────────────────────────────────────────────┘
            ├──► RESTART → [ZoneInfoScreen: "Zone 1 – Clouds"]
            └──► MENU    → [MainMenuScreen]
```

---

## 4. Core Gameplay Loop

1. **Fall** — diver descends at a constant base speed; camera follows.  
2. **Steer** — player tilts device to move diver left/right.  
3. **Dodge** — platforms scroll in from below; each platform has exactly one gap.  
4. **Collect** — coins and power-up capsules float in the space between platforms.  
5. **Zone change** — at depth milestones the active zone transitions, raising speed and hazard density.  
6. **Death** — any solid collision with a platform ends the run immediately.  
7. **Score** — distance in metres increments every frame; coins add bonus points.  

### Power-Up Effects
| Power-Up | Effect | Duration |
|----------|--------|----------|
| Parachute | Halves fall speed, wider gap tolerance | 5 s |
| Magnet | Pulls coins within 200 px radius | 8 s |
| Shield | One collision negated, diver bounces off | until hit or 10 s |

Only one power-up active at a time; collecting a second replaces the first.

---

## 5. Per-Screen Detail

### 5.1 MainMenuScreen
- **Background:** animated cloud parallax (two layers scrolling upward to imply falling).  
- **UI elements:**  
  - Game logo top-centre  
  - PLAY button (large, centre)  
  - SETTINGS icon (gear, top-right)  
  - LEADERBOARD icon (trophy, top-left)  
  - POWER-UPS button (bottom-centre)  
  - Best-score label (bottom strip)

### 5.2 TutorialScreen
- Full-screen overlay on first launch only.  
- Animated phone icon tilting left/right with arrow indicators.  
- Text: "Tilt to steer your diver through the gaps!"  
- TAP ANYWHERE to dismiss; sets `tutorialSeen = true` in prefs.

### 5.3 ZoneInfoScreen
- Shown for 2.5 s (or tap to skip) between zones.  
- Large zone name text, brief description, zone-icon illustration.  
- Animated entry: zone card slides in from bottom.  
- Depth milestone shown ("Entering at 0 m / 500 m / 1200 m").

### 5.4 CloudZoneScreen  *(gameplay)*
- Zone 1: 0 – 499 m  
- Background: bright sky blue, fluffy cloud sprites drifting.  
- Platforms: wide white/grey cloud slabs, slow horizontal drift (±80 px/s).  
- Hazards: none beyond platforms.  
- Coin density: 3–5 coins per gap.  
- Speed multiplier: 1.0×  
- HUD: score label (top-left), depth meter (top-right), power-up icon (bottom-centre), active power-up timer bar.

### 5.5 StormZoneScreen  *(gameplay)*
- Zone 2: 500 – 1199 m  
- Background: dark purple-grey, lightning flashes at random intervals.  
- Platforms: dark storm-cloud slabs, faster drift (±130 px/s), some platforms crumble after 1.5 s of diver contact proximity.  
- Hazards: wind gusts — brief horizontal force applied to diver (±15 px/s impulse, 0.4 s).  
- Coin density: 4–6 coins per gap.  
- Speed multiplier: 1.4×  
- HUD: same as CloudZone + lightning warning flash before gust.

### 5.6 UndergroundScreen  *(gameplay)*
- Zone 3: 1200 m+ (infinite)  
- Background: deep dark cave, glowing stalactites, lava glow at bottom edge.  
- Platforms: stone/rock slabs, fast drift (±180 px/s), some pairs of platforms leave very narrow gaps.  
- Hazards: falling rocks (small debris from top, must dodge sideways).  
- Coin density: 5–7 coins per gap, some coins replaced by gem (worth 5× coin).  
- Speed multiplier: 1.8× (scales +0.05× per 200 m past 1200 m).  
- HUD: same + rock-warning arrow above incoming debris.

### 5.7 PowerUpScreen
- Grid of three power-up cards (Parachute, Magnet, Shield).  
- Each card: icon, name, description, colour-coded rarity indicator.  
- Info-only screen (no unlock gate in v1.0).  
- BACK button returns to MainMenuScreen.

### 5.8 GameOverScreen
- Diver crash animation plays (0.8 s).  
- Panels: "GAME OVER" title, SCORE (large), BEST SCORE, coins collected this run.  
- Buttons: RESTART, MENU.  
- If new high score: "NEW RECORD!" banner animates.

### 5.9 LeaderboardScreen
- Scrollable list of top-10 local scores.  
- Each row: rank, score, date.  
- CLEAR button (with confirmation dialog) resets list.  
- BACK button.

### 5.10 SettingsScreen
- Music volume slider (0–100 %).  
- SFX volume slider (0–100 %).  
- Tilt sensitivity slider (1–5, default 3).  
- Vibration toggle (on/off).  
- BACK button auto-saves.

---

## 6. Game Objects

| Object | Description | Behaviour |
|--------|-------------|-----------|
| `Diver` | Player character, 64×64 px | Moves left/right via tilt; constant downward velocity + gravity |
| `Platform` | Horizontal slab with one gap | Scrolls upward at zone speed; gap position randomised each spawn |
| `Coin` | Gold circle, 24×24 px | Static; collected on overlap; +10 score |
| `Gem` | Purple diamond, 24×24 px | Underground only; +50 score |
| `ParachuteCapsule` | Green capsule icon | Floats in gap; activates parachute on collect |
| `MagnetCapsule` | Blue capsule icon | Activates magnet on collect |
| `ShieldCapsule` | Orange capsule icon | Activates shield on collect |
| `FallingRock` | Grey debris 20–40 px | Underground only; falls from top at random x; dodge or lose |
| `WindGust` | Invisible force zone | Storm only; brief horizontal impulse to diver |
| `LightningFlash` | Screen-wide white flash | Storm only; cosmetic + 0.1 s warning before gust |

---

## 7. Controls

**Primary:** Accelerometer (tilt)  
- Device tilt on X-axis maps to diver horizontal velocity.  
- `tiltSensitivity` setting scales the mapping (range 0.5×–2.5×, step 0.5).  
- Dead zone: ±2° from neutral to prevent drift.  
- Diver is clamped to screen edges (cannot exit left/right bounds).

**Secondary touch:**  
- Tap anywhere during gameplay: no effect (prevents accidental taps).  
- All menu navigation via tap/button.

**No gyroscope required** — accelerometer only.

---

## 8. Scoring & Difficulty

### Score Formula
```
totalScore = (distanceFallen × 1) + (coinsCollected × 10) + (gemsCollected × 50)
```

### Difficulty Progression
| Depth Range | Zone | Fall Speed | Platform Speed | Gap Width | Platform Density |
|-------------|------|-----------|---------------|-----------|-----------------|
| 0–499 m | Cloud | 200 px/s | ±80 px/s | 160 px | 1 platform / 280 px |
| 500–1199 m | Storm | 280 px/s | ±130 px/s | 140 px | 1 platform / 240 px |
| 1200+ m | Underground | 360 px/s → scales | ±180 px/s | 120 px → scales | 1 platform / 200 px |

Underground scaling: every 200 m past 1200 m, fall speed +10 px/s, gap width −4 px (min 80 px).

### High Score
- Persisted locally; top-10 stored.  
- Displayed on GameOverScreen and LeaderboardScreen.

---

## 9. Asset List

All filenames are relative to `assets/`.

### Sprites (characters / objects)
| File | Visual Description |
|------|--------------------|
| `sprites/character/diver_idle.png` | Sky diver facing down, arms/legs spread, jumpsuit coloured blue-yellow |
| `sprites/character/diver_left.png` | Diver leaning left |
| `sprites/character/diver_right.png` | Diver leaning right |
| `sprites/character/diver_crash.png` | Diver tumbling/spinning — used in GameOver animation |
| `sprites/character/diver_parachute.png` | Diver with open parachute above head |
| `sprites/character/diver_shield.png` | Diver surrounded by orange bubble outline |
| `sprites/object/coin.png` | Gold coin, front-facing circle, 24×24 px |
| `sprites/object/gem.png` | Purple diamond, faceted, 24×24 px |
| `sprites/object/capsule_parachute.png` | Green pill capsule with parachute icon |
| `sprites/object/capsule_magnet.png` | Blue pill capsule with magnet icon |
| `sprites/object/capsule_shield.png` | Orange pill capsule with shield icon |
| `sprites/object/rock_small.png` | Jagged grey rock, 20×20 px |
| `sprites/object/rock_large.png` | Jagged grey rock, 40×40 px |

### Tilesets / Platforms
| File | Visual Description |
|------|--------------------|
| `sprites/tileset/platform_cloud.png` | Fluffy white/grey cloud slab, soft rounded edges, 480×40 px |
| `sprites/tileset/platform_storm.png` | Dark purple-grey storm-cloud slab, jagged edge, crackling outline |
| `sprites/tileset/platform_underground.png` | Brown/grey stone slab, cracked surface, mossy edges |

### Backgrounds
| File | Visual Description |
|------|--------------------|
| `backgrounds/game/bg_cloud.png` | Bright cyan-blue gradient sky, sparse cloud wisps |
| `backgrounds/game/bg_storm.png` | Dark violet-grey thunderstorm sky, rain streaks overlay |
| `backgrounds/game/bg_underground.png` | Near-black cave, orange lava glow at bottom, distant stalactites |
| `backgrounds/menu/bg_menu.png` | Layered light-blue sky with drifting cloud puffs, hero diver silhouette |

### UI
| File | Visual Description |
|------|--------------------|
| `sprites/ui/logo.png` | "SKY DIVER" text logo, cloud-and-parachute motif, bold white with blue shadow |
| `sprites/ui/btn_play.png` | Large rounded rectangle, bright blue, "PLAY" text |
| `sprites/ui/btn_restart.png` | Rounded rectangle, green, "RESTART" |
| `sprites/ui/btn_menu.png` | Rounded rectangle, grey, "MENU" |
| `sprites/ui/btn_back.png` | Arrow-left icon button |
| `sprites/ui/icon_settings.png` | Gear icon, white, 64×64 px |
| `sprites/ui/icon_trophy.png` | Trophy icon, gold, 64×64 px |
| `sprites/ui/icon_powerup.png` | Star-burst icon, yellow, 64×64 px |
| `sprites/ui/hud_bar_bg.png` | Dark semi-transparent strip, 400×20 px (power-up timer background) |
| `sprites/ui/hud_bar_fill.png` | Coloured fill for timer bar (colour tinted per power-up) |
| `sprites/ui/panel_gameover.png` | Dark translucent rounded panel, 600×800 px |
| `sprites/ui/zone_cloud_icon.png` | Sun peeking through cloud, 128×128 px |
| `sprites/ui/zone_storm_icon.png` | Lightning bolt through cloud, 128×128 px |
| `sprites/ui/zone_underground_icon.png` | Cave mouth with glow, 128×128 px |
| `sprites/ui/new_record_banner.png` | Gold star-burst "NEW RECORD!" text badge |
| `sprites/ui/phone_tilt.png` | Simplified phone outline with tilt arrow, tutorial graphic |

### Effects
| File | Visual Description |
|------|--------------------|
| `sprites/effect/lightning_flash.png` | Full-screen white flash overlay, 1×1 px stretched |
| `sprites/effect/magnet_ring.png` | Pulsing blue circle outline, 400×400 px — coin-attraction radius indicator |
| `sprites/effect/coin_collect.png` | Sparkle burst, 5-frame strip, 32×32 px per frame |
| `sprites/effect/shield_break.png` | Orange shatter burst, 4-frame strip, 96×96 px per frame |

### Sounds
| File | Usage |
|------|-------|
| `sounds/music_menu.ogg` | Loops on MainMenuScreen |
| `sounds/music_clouds.ogg` | Loops during Cloud zone |
| `sounds/music_storm.ogg` | Loops during Storm zone |
| `sounds/music_underground.ogg` | Loops during Underground zone |
| `sounds/sfx_coin.ogg` | Coin collected |
| `sounds/sfx_gem.ogg` | Gem collected |
| `sounds/sfx_powerup.ogg` | Any capsule collected |
| `sounds/sfx_shield_break.ogg` | Shield absorbs hit |
| `sounds/sfx_crash.ogg` | Diver hits platform — game over |
| `sounds/sfx_wind.ogg` | Storm gust |
| `sounds/sfx_thunder.ogg` | Lightning flash |
| `sounds/sfx_btn.ogg` | Any button tap |
| `sounds/sfx_zone_change.ogg` | Zone transition stinger |

### Fonts
| File | Usage |
|------|-------|
| `fonts/font1.ttf` | Primary display font — score, titles |
| `fonts/font2.ttf` | Secondary UI font — labels, descriptions |
| `fonts/Roboto-Regular.ttf` | Fallback body text |

---

## 10. Visual Style

- **Art style:** Clean vector-inspired 2-D with bold outlines; slight cartoonish exaggeration.  
- **Palette per zone:**  
  - *Cloud:* Sky blues (#87CEEB, #B0E0FF), whites, warm sunshine yellows.  
  - *Storm:* Dark purples (#3A1C5C, #5C3078), electric blue-white lightning accents.  
  - *Underground:* Near-black (#1A1008), warm amber/orange lava glow (#FF6B00), muted stone browns.  
- **HUD:** Semi-transparent dark bars; white text with 1 px black shadow; minimal UI clutter.  
- **Animations:** Diver lean on tilt (frame swap); coin sparkle; power-up pulse glow.  
- **Screen resolution target:** 1080×1920 (portrait). Use a virtual viewport of 540×960 logical units; LibGDX `FitViewport`.

---

## 11. Data Persistence (SharedPreferences)

All stored under preference file name `"SkyDiverPrefs"`.

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `highScore` | `int` | `0` | All-time best score |
| `leaderboard_score_0..9` | `int` | `0` | Top-10 scores (indexed) |
| `leaderboard_date_0..9` | `String` | `""` | Date strings for top-10 |
| `musicVolume` | `float` | `1.0` | 0.0–1.0 |
| `sfxVolume` | `float` | `1.0` | 0.0–1.0 |
| `tiltSensitivity` | `int` | `3` | 1–5 |
| `vibrationEnabled` | `boolean` | `true` | On/off |
| `tutorialSeen` | `boolean` | `false` | Skip tutorial after first run |
| `totalCoinsEver` | `int` | `0` | Lifetime coins (future use) |
| `gamesPlayed` | `int` | `0` | Lifetime run count (future use) |

---

## 12. Technical Constraints

- **Engine:** LibGDX (Java) targeting Android API 24+.  
- **Screen manager:** `Game` + `Screen` interface; screens instantiated lazily, disposed on exit.  
- **Physics:** Manual integration only — no Box2D. Diver velocity updated each `delta`; platform Y position decremented by zone speed each frame.  
- **Tilt input:** `Gdx.input.getAccelerometerX()` mapped to diver `velocityX`; scaled by `tiltSensitivity`.  
- **Collision:** AABB rectangles for diver vs platform (top edge only), diver vs coins/capsules/rocks (centre-circle approximation, radius 20 px).  
- **Object pooling:** Platforms, coins, rocks use `Pool<T>` to avoid GC pressure.  
- **Viewport:** `FitViewport(540, 960)` — letterbox on tablets; all game coordinates in logical units.  
- **Asset manager:** `AssetManager` for async loading; loading screen not in scope (instant load assumed given small asset set).  
- **No network / no ads in v1.0.**  
- **Portrait orientation only** (`screenOrientation="portrait"` in manifest).

---

## 13. Out of Scope (v1.0)

- Online/cloud leaderboards  
- Achievement system  
- Character skins / cosmetics shop  
- Ad integration  
- IAP  
- Haptic feedback beyond simple vibration toggle  
- Tablet-specific layouts  
- Localisation (English only)  
- Game Center / Google Play Games Services  
- Replays or ghost runs  
- Procedurally generated music  
- A fourth or deeper zone  
```