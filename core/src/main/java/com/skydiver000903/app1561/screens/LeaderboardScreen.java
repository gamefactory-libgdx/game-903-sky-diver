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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LeaderboardScreen implements Screen {

    private final MainGame        game;
    private final StretchViewport viewport;
    private       Stage           stage;

    private static final String BG = "ui/screen_leaderboard.png";

    // ─────────────────────────────────────────────────────────────────────────
    /**
     * Save a score into the persistent top-10 leaderboard (sorted descending).
     * Also updates the all-time high-score key.
     */
    public static void addScore(int score) {
        if (score <= 0) return;

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);

        // Load existing top-10
        int[]    scores = new int[Constants.LEADERBOARD_SIZE];
        String[] dates  = new String[Constants.LEADERBOARD_SIZE];
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_LB_SCORE_PREFIX + i, 0);
            dates[i]  = prefs.getString( Constants.PREF_LB_DATE_PREFIX  + i, "");
        }

        // Find insertion point (descending order)
        int insertAt = -1;
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            if (score > scores[i]) {
                insertAt = i;
                break;
            }
        }

        if (insertAt >= 0) {
            // Shift entries down to make room
            for (int i = Constants.LEADERBOARD_SIZE - 1; i > insertAt; i--) {
                scores[i] = scores[i - 1];
                dates[i]  = dates[i - 1];
            }
            scores[insertAt] = score;
            dates[insertAt]  = new SimpleDateFormat("MM/dd/yy", Locale.US).format(new Date());

            for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
                prefs.putInteger(Constants.PREF_LB_SCORE_PREFIX + i, scores[i]);
                prefs.putString( Constants.PREF_LB_DATE_PREFIX  + i, dates[i]);
            }
        }

        // Update all-time high score
        int highScore = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        if (score > highScore) {
            prefs.putInteger(Constants.PREF_HIGH_SCORE, score);
        }

        prefs.flush();
    }

    // ─────────────────────────────────────────────────────────────────────────
    public LeaderboardScreen(MainGame game) {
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
        Label.LabelStyle titleStyle  = new Label.LabelStyle(game.fontTitle, Color.WHITE);
        Label.LabelStyle headerStyle = new Label.LabelStyle(game.fontSmall,
                Color.valueOf(Constants.COLOR_PRIMARY));
        Label.LabelStyle rowStyle    = new Label.LabelStyle(game.fontSmall, Color.WHITE);

        // ── Title  top-Y=30 size=300×60  →  libgdxY = 764
        Label titleLabel = new Label("LEADERBOARD", titleStyle);
        titleLabel.setSize(300f, 60f);
        titleLabel.setAlignment(Align.center);
        titleLabel.setPosition((Constants.WORLD_WIDTH - 300f) / 2f, 764f);
        stage.addActor(titleLabel);

        // ── Column headers  top-Y=208 size=*×32  →  libgdxY = 614
        Label rankHeader = new Label("RANK", headerStyle);
        rankHeader.setPosition(40f, 614f);
        stage.addActor(rankHeader);

        Label dateHeader = new Label("DATE", headerStyle);
        dateHeader.setPosition(120f, 614f);
        stage.addActor(dateHeader);

        Label scoreHeader = new Label("SCORE", headerStyle);
        scoreHeader.setAlignment(Align.right);
        scoreHeader.setSize(120f, 32f);
        scoreHeader.setPosition(Constants.WORLD_WIDTH - 40f - 120f, 614f);
        stage.addActor(scoreHeader);

        // ── Rows  first row top-Y=250 size=400×44  →  libgdxY = 560, gap=48
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        float rowY = 560f;
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            int    s = prefs.getInteger(Constants.PREF_LB_SCORE_PREFIX + i, 0);
            String d = prefs.getString( Constants.PREF_LB_DATE_PREFIX  + i, "");

            Label.LabelStyle style = (i == 0 && s > 0)
                    ? new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_ACCENT))
                    : rowStyle;

            // Rank
            Label rankLabel = new Label("#" + (i + 1), style);
            rankLabel.setPosition(40f, rowY);
            stage.addActor(rankLabel);

            // Date
            Label dateLabel = new Label(d.isEmpty() ? "--" : d, style);
            dateLabel.setPosition(120f, rowY);
            stage.addActor(dateLabel);

            // Score
            Label scoreLabel = new Label(s > 0 ? String.valueOf(s) : "--", style);
            scoreLabel.setAlignment(Align.right);
            scoreLabel.setSize(120f, 44f);
            scoreLabel.setPosition(Constants.WORLD_WIDTH - 40f - 120f, rowY);
            stage.addActor(scoreLabel);

            rowY -= 48f;
        }

        // ── CLEAR button — placed to the right of BACK
        TextButton clearBtn = UiFactory.makeButton("CLEAR", rectStyle, 140f, 44f);
        clearBtn.setPosition(Constants.WORLD_WIDTH - 40f - 140f, 40f);
        clearBtn.setColor(Color.valueOf(Constants.COLOR_ACCENT));
        clearBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        clearBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                clearLeaderboard();
                // Rebuild stage with cleared data
                stage.dispose();
                stage = new Stage(viewport, game.batch);
                buildUI();
                registerInput();
            }
        });
        stage.addActor(clearBtn);

        // ── BACK  top-Y=762 size=200×52  →  libgdxY = 40
        TextButton backBtn = UiFactory.makeButton("BACK", rectStyle, 180f, 52f);
        backBtn.setPosition(40f, 40f);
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
    private void clearLeaderboard() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            prefs.putInteger(Constants.PREF_LB_SCORE_PREFIX + i, 0);
            prefs.putString( Constants.PREF_LB_DATE_PREFIX  + i, "");
        }
        prefs.putInteger(Constants.PREF_HIGH_SCORE, 0);
        prefs.flush();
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
