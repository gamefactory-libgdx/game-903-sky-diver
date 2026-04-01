package com.skydiver000903.app1561.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.skydiver000903.app1561.Constants;
import com.skydiver000903.app1561.MainGame;
import com.skydiver000903.app1561.UiFactory;

public class TutorialScreen implements Screen {

    private final MainGame game;
    private Stage stage;
    private StretchViewport viewport;
    private OrthographicCamera camera;
    private ShapeRenderer sr;

    private static final String BG = "ui/screen_tutorial.png";

    public TutorialScreen(MainGame game) {
        this.game = game;
        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        buildUI();
        registerInput();
    }

    private void buildUI() {
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.valueOf(Constants.COLOR_PRIMARY));
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,  Color.WHITE);
        Label.LabelStyle smallStyle = new Label.LabelStyle(game.fontSmall, Color.WHITE);

        // Title: top-Y=162, h=52 → libgdxY = 854-162-52 = 640
        Label title = new Label("HOW TO PLAY", titleStyle);
        title.setPosition((Constants.WORLD_WIDTH - title.getPrefWidth()) / 2f, 640f);
        stage.addActor(title);

        // Row 1 — Tilt Left: desc at top-Y=238, x=160, h=44 → libgdxY=572
        Label leftLabel = new Label("Tilt LEFT  →  steer left", bodyStyle);
        leftLabel.setPosition(160f, 572f);
        stage.addActor(leftLabel);

        // Row 2 — Tilt Right: desc at top-Y=378, x=160, h=44 → libgdxY=432
        Label rightLabel = new Label("Tilt RIGHT  →  steer right", bodyStyle);
        rightLabel.setPosition(160f, 432f);
        stage.addActor(rightLabel);

        // Row 3 — Avoid: desc at top-Y=518, x=160, h=44 → libgdxY=292
        Label avoidLabel = new Label("Avoid the platforms!", bodyStyle);
        avoidLabel.setPosition(160f, 292f);
        stage.addActor(avoidLabel);

        // Sub-hint
        Label hintLabel = new Label("Collect coins for bonus score", smallStyle);
        hintLabel.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        hintLabel.setPosition(160f, 248f);
        stage.addActor(hintLabel);

        // GOT IT button: top-Y=720, h=64 → libgdxY=70, centered, w=280
        TextButton.TextButtonStyle btnStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton gotItBtn = UiFactory.makeButton("GOT IT", btnStyle, 280f, 64f);
        gotItBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 70f);
        gotItBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        gotItBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        gotItBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                dismiss();
            }
        });
        stage.addActor(gotItBtn);

        // Tap anywhere also dismisses
        stage.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                dismiss();
                return true;
            }
        });
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(stage);
    }

    private void dismiss() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        prefs.putBoolean(Constants.PREF_TUTORIAL_SEEN, true);
        prefs.flush();
        game.setScreen(new MainMenuScreen(game));
    }

    @Override public void show() {
        registerInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setColor(Color.WHITE);
        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        // Draw icon circles using ShapeRenderer at arrow icon positions
        // top-Y=220 → libgdxY=554, icon at x=60, size=80
        sr.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        sr.circle(100f, 554f + 40f, 36f, 20);  // row1 icon (left arrow)
        sr.circle(100f, 414f + 40f, 36f, 20);  // row2 icon (right arrow)
        sr.circle(100f, 274f + 40f, 36f, 20);  // row3 icon (avoid)
        sr.end();

        // Draw arrow symbols inside the circles
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        // Left arrow in row1 circle
        sr.triangle(76f, 598f, 100f, 610f, 100f, 586f);
        // Right arrow in row2 circle
        sr.triangle(124f, 458f, 100f, 470f, 100f, 446f);
        // X mark in row3 circle (two lines via triangles)
        sr.rectLine(82f, 328f, 118f, 292f, 3f);
        sr.rectLine(82f, 292f, 118f, 328f, 3f);
        sr.end();

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { stage.dispose(); sr.dispose(); }
}
