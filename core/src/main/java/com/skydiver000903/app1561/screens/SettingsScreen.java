package com.skydiver000903.app1561.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.skydiver000903.app1561.Constants;
import com.skydiver000903.app1561.MainGame;
import com.skydiver000903.app1561.UiFactory;

public class SettingsScreen implements Screen {

    private final MainGame        game;
    private final StretchViewport viewport;
    private final Stage           stage;
    private final Preferences     prefs;

    private static final String BG = "ui/screen_settings.png";

    // Toggle state
    private boolean musicOn;
    private boolean sfxOn;
    private boolean vibrationOn;
    private int     tiltSensitivity;

    // Dynamic labels / buttons that need updating
    private TextButton musicToggleBtn;
    private TextButton sfxToggleBtn;
    private TextButton vibrationToggleBtn;
    private Label      tiltValueLabel;

    // Palette
    private static final Color COLOR_ON  = Color.valueOf(Constants.COLOR_PRIMARY);
    private static final Color COLOR_OFF = new Color(0.35f, 0.35f, 0.35f, 1f);

    public SettingsScreen(MainGame game) {
        this.game = game;
        viewport  = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage     = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        prefs           = Gdx.app.getPreferences(Constants.PREFS_NAME);
        musicOn         = prefs.getBoolean(Constants.PREF_MUSIC,      true);
        sfxOn           = prefs.getBoolean(Constants.PREF_SFX,        true);
        vibrationOn     = prefs.getBoolean(Constants.PREF_VIBRATION,  true);
        tiltSensitivity = prefs.getInteger(Constants.PREF_TILT_SENSITIVITY,
                                           Constants.TILT_SENSITIVITY_DEFAULT);

        // Sync game state from prefs
        game.musicEnabled     = musicOn;
        game.sfxEnabled       = sfxOn;
        game.vibrationEnabled = vibrationOn;

        buildUI();
        registerInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void buildUI() {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);
        Label.LabelStyle bodyStyle   = new Label.LabelStyle(game.fontBody,  Color.WHITE);
        Label.LabelStyle titleStyle  = new Label.LabelStyle(game.fontTitle, Color.WHITE);

        // ── SETTINGS title  top-Y=30 size=280×60  →  libgdxY = 854-30-60 = 764
        Label titleLabel = new Label("SETTINGS", titleStyle);
        titleLabel.setSize(280f, 60f);
        titleLabel.setAlignment(Align.center);
        titleLabel.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 764f);
        stage.addActor(titleLabel);

        // ── MUSIC row  top-Y=148 size label=160×44, toggle=80×44  →  libgdxY = 662
        Label musicLabel = new Label("MUSIC", bodyStyle);
        musicLabel.setPosition(40f, 662f);
        stage.addActor(musicLabel);

        musicToggleBtn = UiFactory.makeButton(musicOn ? "ON" : "OFF", rectStyle, 80f, 44f);
        musicToggleBtn.setPosition(Constants.WORLD_WIDTH - 40f - 80f, 662f); // x=360
        applyToggleColor(musicToggleBtn, musicOn);
        musicToggleBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                musicOn = !musicOn;
                game.musicEnabled = musicOn;
                prefs.putBoolean(Constants.PREF_MUSIC, musicOn);
                prefs.flush();
                if (game.currentMusic != null) {
                    if (musicOn) game.currentMusic.play();
                    else         game.currentMusic.pause();
                }
                musicToggleBtn.setText(musicOn ? "ON" : "OFF");
                applyToggleColor(musicToggleBtn, musicOn);
                game.playSound("sounds/sfx/sfx_toggle.ogg", 0.5f);
            }
        });
        stage.addActor(musicToggleBtn);

        // ── SFX row  top-Y=268 size label=160×44, toggle=80×44  →  libgdxY = 542
        Label sfxLabel = new Label("SFX", bodyStyle);
        sfxLabel.setPosition(40f, 542f);
        stage.addActor(sfxLabel);

        sfxToggleBtn = UiFactory.makeButton(sfxOn ? "ON" : "OFF", rectStyle, 80f, 44f);
        sfxToggleBtn.setPosition(Constants.WORLD_WIDTH - 40f - 80f, 542f); // x=360
        applyToggleColor(sfxToggleBtn, sfxOn);
        sfxToggleBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                sfxOn = !sfxOn;
                game.sfxEnabled = sfxOn;
                prefs.putBoolean(Constants.PREF_SFX, sfxOn);
                prefs.flush();
                sfxToggleBtn.setText(sfxOn ? "ON" : "OFF");
                applyToggleColor(sfxToggleBtn, sfxOn);
                // Play the toggle sound only if SFX is now enabled
                if (sfxOn) game.playSound("sounds/sfx/sfx_toggle.ogg", 0.5f);
            }
        });
        stage.addActor(sfxToggleBtn);

        // ── TILT SENSITIVITY row  top-Y=388 →  libgdxY = 422
        Label tiltLabel = new Label("TILT SENSITIVITY", bodyStyle);
        tiltLabel.setPosition(40f, 422f);
        stage.addActor(tiltLabel);

        // Show current value with +/- buttons (range 1-5)
        TextButton tiltMinusBtn = UiFactory.makeButton("-", smallStyle, 44f, 44f);
        tiltMinusBtn.setPosition(Constants.WORLD_WIDTH - 40f - 44f - 50f - 44f, 422f); // x=258
        tiltMinusBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        tiltMinusBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        tiltMinusBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (tiltSensitivity > 1) {
                    tiltSensitivity--;
                    saveTilt();
                    game.playSound("sounds/sfx/sfx_button_click.ogg");
                }
            }
        });
        stage.addActor(tiltMinusBtn);

        tiltValueLabel = new Label(String.valueOf(tiltSensitivity), bodyStyle);
        tiltValueLabel.setSize(50f, 44f);
        tiltValueLabel.setAlignment(Align.center);
        tiltValueLabel.setPosition(Constants.WORLD_WIDTH - 40f - 44f - 50f, 422f); // x=302
        stage.addActor(tiltValueLabel);

        TextButton tiltPlusBtn = UiFactory.makeButton("+", smallStyle, 44f, 44f);
        tiltPlusBtn.setPosition(Constants.WORLD_WIDTH - 40f - 44f, 422f); // x=396
        tiltPlusBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        tiltPlusBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        tiltPlusBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (tiltSensitivity < 5) {
                    tiltSensitivity++;
                    saveTilt();
                    game.playSound("sounds/sfx/sfx_button_click.ogg");
                }
            }
        });
        stage.addActor(tiltPlusBtn);

        // ── VIBRATION row  top-Y=508 →  libgdxY = 302
        Label vibLabel = new Label("VIBRATION", bodyStyle);
        vibLabel.setPosition(40f, 302f);
        stage.addActor(vibLabel);

        vibrationToggleBtn = UiFactory.makeButton(vibrationOn ? "ON" : "OFF", rectStyle, 80f, 44f);
        vibrationToggleBtn.setPosition(Constants.WORLD_WIDTH - 40f - 80f, 302f); // x=360
        applyToggleColor(vibrationToggleBtn, vibrationOn);
        vibrationToggleBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                vibrationOn = !vibrationOn;
                game.vibrationEnabled = vibrationOn;
                prefs.putBoolean(Constants.PREF_VIBRATION, vibrationOn);
                prefs.flush();
                vibrationToggleBtn.setText(vibrationOn ? "ON" : "OFF");
                applyToggleColor(vibrationToggleBtn, vibrationOn);
                game.playSound("sounds/sfx/sfx_toggle.ogg", 0.5f);
            }
        });
        stage.addActor(vibrationToggleBtn);

        // ── BACK button  top-Y=762 size=200×52  →  libgdxY = 40
        TextButton backBtn = UiFactory.makeButton("BACK", rectStyle, 200f, 52f);
        backBtn.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 40f);
        backBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        backBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_back.ogg");
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void applyToggleColor(TextButton btn, boolean isOn) {
        btn.setColor(isOn ? COLOR_ON : COLOR_OFF);
        btn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
    }

    private void saveTilt() {
        prefs.putInteger(Constants.PREF_TILT_SENSITIVITY, tiltSensitivity);
        prefs.flush();
        tiltValueLabel.setText(String.valueOf(tiltSensitivity));
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.playSound("sounds/sfx/sfx_button_back.ogg");
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }
        }));
    }

    // ── Screen interface ──────────────────────────────────────────────────────
    @Override public void show()   { registerInput(); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setColor(Color.WHITE);
        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0f, 0f, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
