package com.skydiver000903.app1561;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.skydiver000903.app1561.screens.MainMenuScreen;

public class MainGame extends Game {

    // ── Shared rendering ──────────────────────────────────────────────────────
    public SpriteBatch  batch;
    public AssetManager manager;

    // ── Fonts ─────────────────────────────────────────────────────────────────
    public BitmapFont fontTitle;   // Iomanoid — titles, score
    public BitmapFont fontBody;    // Stormfaze — labels, buttons
    public BitmapFont fontSmall;   // Stormfaze small — HUD details
    public BitmapFont fontScore;   // Iomanoid large — score display

    // ── Audio state ───────────────────────────────────────────────────────────
    public boolean musicEnabled = true;
    public boolean sfxEnabled   = true;
    public Music   currentMusic = null;

    // ── Vibration ─────────────────────────────────────────────────────────────
    public boolean vibrationEnabled = true;

    @Override
    public void create() {
        batch   = new SpriteBatch();
        manager = new AssetManager();

        generateFonts();
        loadCoreAssets();
        manager.finishLoading();

        // Load saved settings
        com.badlogic.gdx.Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        musicEnabled    = prefs.getBoolean(Constants.PREF_MUSIC,     true);
        sfxEnabled      = prefs.getBoolean(Constants.PREF_SFX,       true);
        vibrationEnabled = prefs.getBoolean(Constants.PREF_VIBRATION, true);

        setScreen(new MainMenuScreen(this));
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void generateFonts() {
        FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/Iomanoid.otf"));
        FreeTypeFontGenerator bodyGen  = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/Stormfaze.otf"));

        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.borderColor = new Color(0f, 0f, 0f, 0.85f);

        // fontBody — 28px
        p.size        = 28;
        p.borderWidth = 2;
        fontBody = bodyGen.generateFont(p);

        // fontSmall — 20px
        p.size        = 20;
        p.borderWidth = 2;
        fontSmall = bodyGen.generateFont(p);

        // fontTitle — 48px
        p.size        = 48;
        p.borderWidth = 3;
        fontTitle = titleGen.generateFont(p);

        // fontScore — 72px
        p.size        = 72;
        p.borderWidth = 3;
        fontScore = titleGen.generateFont(p);

        titleGen.dispose();
        bodyGen.dispose();
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void loadCoreAssets() {
        // Button sprites
        manager.load("ui/buttons/button_rectangle_depth_gradient.png", Texture.class);
        manager.load("ui/buttons/button_rectangle_depth_flat.png",     Texture.class);
        manager.load("ui/buttons/button_round_depth_gradient.png",     Texture.class);
        manager.load("ui/buttons/button_round_depth_flat.png",         Texture.class);
        manager.load("ui/buttons/star.png",                            Texture.class);
        manager.load("ui/buttons/star_outline.png",                    Texture.class);

        // Settings gear icon
        manager.load("ui/icons/settings_gear.png", Texture.class);

        // Music
        manager.load("sounds/music/music_menu.ogg",      Music.class);
        manager.load("sounds/music/music_gameplay.ogg",  Music.class);
        manager.load("sounds/music/music_game_over.ogg", Music.class);

        // SFX
        manager.load("sounds/sfx/sfx_button_click.ogg",   Sound.class);
        manager.load("sounds/sfx/sfx_button_back.ogg",    Sound.class);
        manager.load("sounds/sfx/sfx_toggle.ogg",         Sound.class);
        manager.load("sounds/sfx/sfx_coin.ogg",           Sound.class);
        manager.load("sounds/sfx/sfx_hit.ogg",            Sound.class);
        manager.load("sounds/sfx/sfx_game_over.ogg",      Sound.class);
        manager.load("sounds/sfx/sfx_level_complete.ogg", Sound.class);
        manager.load("sounds/sfx/sfx_power_up.ogg",       Sound.class);
    }

    // ─────────────────────────────────────────────────────────────────────────
    /** Play looping music. Does nothing if the same track is already playing. */
    public void playMusic(String path) {
        Music requested = manager.get(path, Music.class);
        if (requested == currentMusic && currentMusic.isPlaying()) return;
        if (currentMusic != null) currentMusic.stop();
        currentMusic = requested;
        currentMusic.setLooping(true);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    /** Play music once (non-looping). Used for game-over jingle. */
    public void playMusicOnce(String path) {
        if (currentMusic != null) currentMusic.stop();
        currentMusic = manager.get(path, Music.class);
        currentMusic.setLooping(false);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    /** Play an SFX sound at full volume. */
    public void playSound(String path) {
        if (sfxEnabled) manager.get(path, Sound.class).play(1.0f);
    }

    /** Play an SFX sound at a specified volume. */
    public void playSound(String path, float volume) {
        if (sfxEnabled) manager.get(path, Sound.class).play(volume);
    }

    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public void dispose() {
        super.dispose();
        fontTitle.dispose();
        fontBody.dispose();
        fontSmall.dispose();
        fontScore.dispose();
        batch.dispose();
        manager.dispose();
    }
}
