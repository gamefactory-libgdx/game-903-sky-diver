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
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.skydiver000903.app1561.Constants;
import com.skydiver000903.app1561.GameState;
import com.skydiver000903.app1561.MainGame;
import com.skydiver000903.app1561.UiFactory;

public class ZoneInfoScreen implements Screen {

    private final MainGame game;
    private final int zoneIndex;
    private final GameState gameState;

    private Stage stage;
    private StretchViewport viewport;
    private OrthographicCamera camera;

    private float timer;
    private boolean transitioning = false;

    private static final String BG = "ui/screen_zoneinfo.png";

    // Zone content: [number label, name label, description]
    private static final String[][] ZONES = {
        { "ZONE 1", "CLOUDS",
          "Dodge drifting cloud platforms.\nCollect coins to boost your score!" },
        { "ZONE 2", "STORM",
          "Treacherous winds ahead!\nWatch for crumbling platforms and gusts!" },
        { "ZONE 3", "UNDERGROUND",
          "Deep cave dangers below!\nFalling rocks and narrowing gaps await!" }
    };

    /** Convenience constructor — no incoming GameState (fresh start). */
    public ZoneInfoScreen(MainGame game, int zoneIndex) {
        this(game, zoneIndex, null);
    }

    public ZoneInfoScreen(MainGame game, int zoneIndex, GameState gameState) {
        this.game      = game;
        this.zoneIndex = Math.max(0, Math.min(2, zoneIndex));
        this.gameState = gameState;
        this.timer     = Constants.ZONE_INFO_DISPLAY_TIME;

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
        Label.LabelStyle numStyle  = new Label.LabelStyle(game.fontBody,  Color.valueOf(Constants.COLOR_PRIMARY));
        Label.LabelStyle nameStyle = new Label.LabelStyle(game.fontTitle, Color.WHITE);
        Label.LabelStyle descStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_PRIMARY));

        String[] data = ZONES[zoneIndex];

        // Zone number: top-Y=200, h=48 → libgdxY=606, centered, w=200
        Label numLabel = new Label(data[0], numStyle);
        numLabel.setPosition((Constants.WORLD_WIDTH - numLabel.getPrefWidth()) / 2f, 606f);
        stage.addActor(numLabel);

        // Zone name: top-Y=262, h=72 → libgdxY=520, centered, w=320
        Label nameLabel = new Label(data[1], nameStyle);
        nameLabel.setPosition((Constants.WORLD_WIDTH - nameLabel.getPrefWidth()) / 2f, 520f);
        stage.addActor(nameLabel);

        // Description: top-Y=360, h=80 → libgdxY=414, centered, w=360
        Label descLabel = new Label(data[2], descStyle);
        descLabel.setWrap(true);
        descLabel.setWidth(360f);
        descLabel.setPosition((Constants.WORLD_WIDTH - 360f) / 2f, 414f);
        stage.addActor(descLabel);

        // Depth hint
        String[] depths = { "Starting from 0 m", "Entering at 500 m", "Entering at 1 200 m" };
        Label depthLabel = new Label(depths[zoneIndex], new Label.LabelStyle(game.fontSmall, Color.LIGHT_GRAY));
        depthLabel.setPosition((Constants.WORLD_WIDTH - depthLabel.getPrefWidth()) / 2f, 370f);
        stage.addActor(depthLabel);

        // CONTINUE button: top-Y=620, h=64 → libgdxY=170, centered, w=280
        TextButton.TextButtonStyle btnStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton continueBtn = UiFactory.makeButton("CONTINUE", btnStyle, 280f, 64f);
        continueBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 170f);
        continueBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        continueBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        continueBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                transition();
            }
        });
        stage.addActor(continueBtn);

        // Tap anywhere skips
        stage.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                transition();
                return true;
            }
        });
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(stage);
    }

    private void transition() {
        if (transitioning) return;
        transitioning = true;
        game.playSound("sounds/sfx/sfx_level_complete.ogg");
        switch (zoneIndex) {
            case 0: game.setScreen(new CloudZoneScreen(game, gameState));      break;
            case 1: game.setScreen(new StormZoneScreen(game, gameState));      break;
            case 2: game.setScreen(new UndergroundScreen(game, gameState));    break;
        }
    }

    @Override public void show() {
        registerInput();
        game.playMusic("sounds/music/music_gameplay.ogg");
    }

    @Override
    public void render(float delta) {
        // Auto-dismiss timer
        if (!transitioning) {
            timer -= delta;
            if (timer <= 0) transition();
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setColor(Color.WHITE);
        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { stage.dispose(); }
}
