package com.skydiver000903.app1561.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.skydiver000903.app1561.Constants;
import com.skydiver000903.app1561.MainGame;
import com.skydiver000903.app1561.UiFactory;

public class PauseScreen implements Screen {

    private final MainGame game;
    private final Screen previousScreen;

    private Stage stage;
    private StretchViewport viewport;
    private OrthographicCamera camera;

    private static final String BG = "backgrounds/game/1.png";

    public PauseScreen(MainGame game, Screen previousScreen) {
        this.game           = game;
        this.previousScreen = previousScreen;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        buildUI();
        registerInput();
    }

    private void buildUI() {
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.valueOf(Constants.COLOR_PRIMARY));

        // "PAUSED" title
        Label pausedLabel = new Label("PAUSED", titleStyle);
        pausedLabel.setPosition((Constants.WORLD_WIDTH - pausedLabel.getPrefWidth()) / 2f, 600f);
        stage.addActor(pausedLabel);

        TextButton.TextButtonStyle btnStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);

        // RESUME button
        TextButton resumeBtn = UiFactory.makeButton("RESUME", btnStyle, 280f, 64f);
        resumeBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 480f);
        resumeBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        resumeBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        resumeBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(previousScreen); // returns to SAME instance → calls show()
            }
        });
        stage.addActor(resumeBtn);

        // RESTART button — starts a fresh run from Zone 1
        TextButton restartBtn = UiFactory.makeButton("RESTART", btnStyle, 280f, 64f);
        restartBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 390f);
        restartBtn.setColor(Color.valueOf(Constants.COLOR_ACCENT));
        restartBtn.getLabel().setColor(Color.WHITE);
        restartBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new ZoneInfoScreen(game, 0, null));
            }
        });
        stage.addActor(restartBtn);

        // MAIN MENU button
        TextButton menuBtn = UiFactory.makeButton("MAIN MENU", btnStyle, 280f, 64f);
        menuBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 300f);
        menuBtn.setColor(Color.GRAY);
        menuBtn.getLabel().setColor(Color.WHITE);
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_back.ogg");
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(menuBtn);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override public void show() {
        registerInput();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setColor(new Color(0.3f, 0.3f, 0.3f, 1f)); // darken background slightly
        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();
        game.batch.setColor(Color.WHITE);

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { stage.dispose(); }
}
