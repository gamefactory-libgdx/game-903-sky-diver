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

public class GameOverScreen implements Screen {

    private final MainGame        game;
    private final StretchViewport viewport;
    private final Stage           stage;

    private final int score;
    private final int coinsCollected;  // extra parameter = coins

    private static final String BG = "ui/screen_gameover.png";

    // ─────────────────────────────────────────────────────────────────────────
    /**
     * @param score          final run score
     * @param extra          coins collected this run
     */
    public GameOverScreen(MainGame game, int score, int extra) {
        this.game           = game;
        this.score          = score;
        this.coinsCollected = extra;

        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage    = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        persistScore();
        buildUI();
        registerInput();
        game.playMusicOnce("sounds/music/music_game_over.ogg");
        game.playSound("sounds/sfx/sfx_game_over.ogg");
    }

    // ─────────────────────────────────────────────────────────────────────────
    /** Save score to leaderboard and update high score. */
    private void persistScore() {
        LeaderboardScreen.addScore(score);

        // Update total coins
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int total = prefs.getInteger(Constants.PREF_TOTAL_COINS, 0) + coinsCollected;
        prefs.putInteger(Constants.PREF_TOTAL_COINS, total);

        int gamesPlayed = prefs.getInteger(Constants.PREF_GAMES_PLAYED, 0) + 1;
        prefs.putInteger(Constants.PREF_GAMES_PLAYED, gamesPlayed);
        prefs.flush();
    }

    // ─────────────────────────────────────────────────────────────────────────
    private void buildUI() {
        TextButton.TextButtonStyle rectStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);
        Label.LabelStyle titleStyle  = new Label.LabelStyle(game.fontTitle, Color.WHITE);
        Label.LabelStyle bodyStyle   = new Label.LabelStyle(game.fontBody,  Color.WHITE);
        Label.LabelStyle scoreStyle  = new Label.LabelStyle(game.fontScore, Color.valueOf(Constants.COLOR_PRIMARY));

        int highScore = Gdx.app.getPreferences(Constants.PREFS_NAME)
                .getInteger(Constants.PREF_HIGH_SCORE, 0);
        boolean newRecord = (score >= highScore && score > 0);

        // ── GAME OVER title  top-Y=140 size=320×72  →  libgdxY = 642
        Label gameOverLabel = new Label("GAME OVER", titleStyle);
        gameOverLabel.setSize(320f, 72f);
        gameOverLabel.setAlignment(Align.center);
        gameOverLabel.setPosition((Constants.WORLD_WIDTH - 320f) / 2f, 642f);
        stage.addActor(gameOverLabel);

        // ── "DISTANCE" sub-heading  top-Y=250 size=220×40  →  libgdxY = 564
        Label distanceHeading = new Label("SCORE", bodyStyle);
        distanceHeading.setSize(220f, 40f);
        distanceHeading.setAlignment(Align.center);
        distanceHeading.setPosition((Constants.WORLD_WIDTH - 220f) / 2f, 564f);
        stage.addActor(distanceHeading);

        // ── Score value  top-Y=298 size=280×64  →  libgdxY = 492
        Label scoreValueLabel = new Label(String.valueOf(score), scoreStyle);
        scoreValueLabel.setSize(280f, 64f);
        scoreValueLabel.setAlignment(Align.center);
        scoreValueLabel.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 492f);
        stage.addActor(scoreValueLabel);

        // ── "BEST" heading  top-Y=382 size=180×36  →  libgdxY = 436
        Label bestHeading = new Label("BEST", bodyStyle);
        bestHeading.setSize(180f, 36f);
        bestHeading.setAlignment(Align.center);
        bestHeading.setPosition((Constants.WORLD_WIDTH - 180f) / 2f, 436f);
        stage.addActor(bestHeading);

        // ── Best value  top-Y=420 size=220×48  →  libgdxY = 386
        Label.LabelStyle bestStyle = new Label.LabelStyle(game.fontBody,
                newRecord ? Color.valueOf(Constants.COLOR_ACCENT) : Color.WHITE);
        Label bestValueLabel = new Label(String.valueOf(highScore), bestStyle);
        bestValueLabel.setSize(220f, 48f);
        bestValueLabel.setAlignment(Align.center);
        bestValueLabel.setPosition((Constants.WORLD_WIDTH - 220f) / 2f, 386f);
        stage.addActor(bestValueLabel);

        // Optional "NEW RECORD!" banner
        if (newRecord) {
            Label newRecordLabel = new Label("NEW RECORD!", new Label.LabelStyle(game.fontBody,
                    Color.valueOf(Constants.COLOR_ACCENT)));
            newRecordLabel.setSize(280f, 36f);
            newRecordLabel.setAlignment(Align.center);
            newRecordLabel.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 340f);
            stage.addActor(newRecordLabel);
        }

        // ── PLAY AGAIN  top-Y=640 size=280×64  →  libgdxY = 150
        TextButton retryBtn = UiFactory.makeButton("PLAY AGAIN", rectStyle, 280f, 64f);
        retryBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 150f);
        retryBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        retryBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        retryBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new ZoneInfoScreen(game, 0));
            }
        });
        stage.addActor(retryBtn);

        // ── MAIN MENU  top-Y=724 size=280×56  →  libgdxY = 74
        TextButton menuBtn = UiFactory.makeButton("MAIN MENU", rectStyle, 280f, 56f);
        menuBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 74f);
        menuBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        menuBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_back.ogg");
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(menuBtn);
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
