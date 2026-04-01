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

public class MainMenuScreen implements Screen {

    private final MainGame       game;
    private final StretchViewport viewport;
    private final Stage           stage;

    private static final String BG = "ui/screen_mainmenu.png";

    public MainMenuScreen(MainGame game) {
        this.game = game;
        viewport  = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage     = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        buildUI();
        registerInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void buildUI() {
        TextButton.TextButtonStyle rectStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);

        // ── Title label  top-Y=120 size=340×80  →  libgdxY = 854-120-80 = 654
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.WHITE);
        Label titleLabel = new Label("SKY DIVER", titleStyle);
        titleLabel.setSize(340f, 80f);
        titleLabel.setAlignment(Align.center);
        titleLabel.setPosition((Constants.WORLD_WIDTH - 340f) / 2f, 654f);
        stage.addActor(titleLabel);

        // ── PLAY  top-Y=320 size=280×64  →  libgdxY = 470
        TextButton playBtn = UiFactory.makeButton("PLAY", rectStyle, 280f, 64f);
        playBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 470f);
        playBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        playBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        playBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
                if (!prefs.getBoolean(Constants.PREF_TUTORIAL_SEEN, false)) {
                    prefs.putBoolean(Constants.PREF_TUTORIAL_SEEN, true);
                    prefs.flush();
                    game.setScreen(new TutorialScreen(game));
                } else {
                    game.setScreen(new ZoneInfoScreen(game, 0));
                }
            }
        });
        stage.addActor(playBtn);

        // ── LEADERBOARD  top-Y=410 size=280×56  →  libgdxY = 388
        TextButton lbBtn = UiFactory.makeButton("LEADERBOARD", rectStyle, 280f, 56f);
        lbBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 388f);
        lbBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        lbBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        lbBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new LeaderboardScreen(game));
            }
        });
        stage.addActor(lbBtn);

        // ── POWER-UPS  top-Y=484 size=280×56  →  libgdxY = 314
        TextButton puBtn = UiFactory.makeButton("POWER-UPS", rectStyle, 280f, 56f);
        puBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 314f);
        puBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        puBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        puBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new PowerUpScreen(game));
            }
        });
        stage.addActor(puBtn);

        // ── SETTINGS  top-Y=558 size=280×56  →  libgdxY = 240
        TextButton settingsBtn = UiFactory.makeButton("SETTINGS", rectStyle, 280f, 56f);
        settingsBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 240f);
        settingsBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        settingsBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        settingsBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new SettingsScreen(game));
            }
        });
        stage.addActor(settingsBtn);

        // ── HIGH SCORE  top-Y=692 size=240×40  →  libgdxY = 122
        int highScore = Gdx.app.getPreferences(Constants.PREFS_NAME)
                .getInteger(Constants.PREF_HIGH_SCORE, 0);
        Label.LabelStyle bodyStyle = new Label.LabelStyle(game.fontBody, Color.WHITE);
        Label highScoreLabel = new Label("BEST: " + highScore, bodyStyle);
        highScoreLabel.setSize(240f, 40f);
        highScoreLabel.setAlignment(Align.center);
        highScoreLabel.setPosition((Constants.WORLD_WIDTH - 240f) / 2f, 122f);
        stage.addActor(highScoreLabel);
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    Gdx.app.exit();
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
