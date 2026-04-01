package com.skydiver000903.app1561.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.skydiver000903.app1561.Constants;
import com.skydiver000903.app1561.MainGame;
import com.skydiver000903.app1561.UiFactory;

public class PowerUpScreen implements Screen {

    private final MainGame game;
    private Stage stage;
    private StretchViewport viewport;
    private OrthographicCamera camera;
    private ShapeRenderer sr;

    private static final String BG = "ui/screen_powerup.png";

    public PowerUpScreen(MainGame game) {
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
        Label.LabelStyle nameStyle  = new Label.LabelStyle(game.fontBody,  Color.WHITE);
        Label.LabelStyle descStyle  = new Label.LabelStyle(game.fontSmall, Color.LIGHT_GRAY);

        // Title: top-Y=30, h=60 → libgdxY=764
        Label title = new Label("POWER-UPS", titleStyle);
        title.setPosition((Constants.WORLD_WIDTH - title.getPrefWidth()) / 2f, 764f);
        stage.addActor(title);

        // ── Parachute card (top-center) ──────────────────────────────────────
        // Slot circle center approx: slot top-Y=180, h=160 → libgdxY=514; center y=514+80=594
        // Name: top-Y=350, h=36 → libgdxY=468
        // Desc: top-Y=394, h=48 → libgdxY=412
        addPowerUpCard(
            "PARACHUTE",
            "Halves fall speed for 5 seconds.\nSlip through gaps with ease!",
            Constants.WORLD_WIDTH / 2f, 594f,   // circle center
            new Color(0.4f, 0.8f, 1f, 1f),      // cyan
            (Constants.WORLD_WIDTH - 200f) / 2f, 468f,
            (Constants.WORLD_WIDTH - 320f) / 2f, 412f,
            nameStyle, descStyle
        );

        // ── Magnet card (bottom-left) ─────────────────────────────────────────
        // Slot: top-Y=460, h=140 → libgdxY=254; center y=254+70=324, x=60+70=130
        // Name: top-Y=612, h=32 → libgdxY=210
        addPowerUpCard(
            "MAGNET",
            "Pulls coins from\n200 px away for 8s!",
            130f, 324f,
            new Color(1f, 0.8f, 0.3f, 1f),  // amber
            40f, 210f,
            40f, 178f,
            nameStyle, descStyle
        );

        // ── Shield card (bottom-right) ────────────────────────────────────────
        // Slot: top-Y=460, h=140 → libgdxY=254; center y=324, x=480-60-70=350
        // Name: top-Y=612, h=32 → libgdxY=210; x=480-40-180=260
        addPowerUpCard(
            "SHIELD",
            "Absorbs one collision.\nActive for up to 10s!",
            350f, 324f,
            new Color(0.5f, 1f, 0.5f, 1f),  // lime green
            260f, 210f,
            260f, 178f,
            nameStyle, descStyle
        );

        // BACK button: top-Y=762, h=52 → libgdxY=40
        TextButton.TextButtonStyle btnStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton backBtn = UiFactory.makeButton("BACK", btnStyle, 200f, 52f);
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

    private void addPowerUpCard(String name, String desc,
                                 float circleX, float circleY,
                                 Color circleColor,
                                 float nameX, float nameY,
                                 float descX, float descY,
                                 Label.LabelStyle nameStyle,
                                 Label.LabelStyle descStyle) {
        Label nameLabel = new Label(name, nameStyle);
        nameLabel.setColor(circleColor);
        nameLabel.setPosition(nameX, nameY);
        stage.addActor(nameLabel);

        Label descLabel = new Label(desc, descStyle);
        descLabel.setWrap(true);
        descLabel.setWidth(200f);
        descLabel.setPosition(descX, descY);
        stage.addActor(descLabel);

        // Circle drawn by ShapeRenderer in render()
        // Store circle info for render
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(stage);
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

        // Draw power-up icon circles
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.setProjectionMatrix(camera.combined);

        // Filled circles (glowing bg)
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0.6f, 1f, 0.15f);
        sr.circle(Constants.WORLD_WIDTH / 2f, 594f, 65f, 40);
        sr.setColor(1f, 0.7f, 0.2f, 0.15f);
        sr.circle(130f, 324f, 55f, 40);
        sr.setColor(0.4f, 1f, 0.4f, 0.15f);
        sr.circle(350f, 324f, 55f, 40);
        sr.end();

        // Outline circles
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.4f, 0.8f, 1f, 0.9f);
        sr.circle(Constants.WORLD_WIDTH / 2f, 594f, 65f, 40);
        sr.setColor(1f, 0.8f, 0.3f, 0.9f);
        sr.circle(130f, 324f, 55f, 40);
        sr.setColor(0.5f, 1f, 0.5f, 0.9f);
        sr.circle(350f, 324f, 55f, 40);
        sr.end();

        // Parachute icon (triangle = canopy + lines)
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.4f, 0.8f, 1f, 0.9f);
        float cx = Constants.WORLD_WIDTH / 2f;
        sr.triangle(cx - 30f, 614f, cx + 30f, 614f, cx, 574f);  // canopy
        sr.rectLine(cx - 15f, 574f, cx - 5f, 557f, 2f);  // left rope
        sr.rectLine(cx + 15f, 574f, cx + 5f, 557f, 2f);  // right rope
        sr.circle(cx, 554f, 5f, 10);                      // diver dot
        // Magnet icon (U-shape approximation)
        sr.setColor(1f, 0.8f, 0.3f, 0.9f);
        sr.rectLine(115f, 345f, 115f, 310f, 4f);
        sr.rectLine(145f, 345f, 145f, 310f, 4f);
        // Shield icon (pentagon-ish = rounded triangle)
        sr.setColor(0.5f, 1f, 0.5f, 0.9f);
        sr.triangle(350f, 350f, 320f, 320f, 380f, 320f);
        sr.rect(327f, 300f, 46f, 22f);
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
