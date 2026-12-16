package racinggame.game;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javafx.animation.AnimationTimer;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import racinggame.model.Vehicle;
import racinggame.track.Boost;
import racinggame.track.Track;
import racinggame.ui.FitToWindow;
import racinggame.ui.SelectScreen;

public class RaceScreen {

    // Layout (design size; FitToWindow scales it to the window):
    // [P1 HUD column] [track area] [P2 HUD column], with the timer and legend in a bar below.
    // Nothing is drawn on top of the track, so the HUD can never hide a car.
    private static final double HUD_W = 190;
    private static final double TRACK_W = 900;
    private static final double TRACK_H = 600;
    private static final double BAR_H = 44;
    private static final double SCENE_W = HUD_W * 2 + TRACK_W;
    private static final double SCENE_H = TRACK_H + BAR_H;

    private static final double SPEED_BAR_W = 150;
    private static final String[] PLAYER_COLORS = {"#ff1744", "#2979ff"};
    private static final String CARD_STYLE = "-fx-background-color: linear-gradient(to bottom, rgba(30,16,64,0.92), rgba(8,4,24,0.92));"
            + "-fx-background-radius: 14; -fx-border-radius: 14; -fx-border-width: 2; -fx-border-color: ";

    private Stage stage;
    private Vehicle car1;
    private Vehicle car2;
    private int laps;

    private Race race;
    private Scene scene;
    private AnimationTimer loop;
    private Set<KeyCode> pressedKeys = new HashSet<>();

    private WorldView view;

    private Label[] positionLabels = new Label[2];
    private Label[] lapLabels = new Label[2];
    private Label[] speedLabels = new Label[2];
    private Label[] statusLabels = new Label[2];
    private Rectangle[] speedFills = new Rectangle[2];
    private Circle[][] checkpointDots = new Circle[2][];
    private String[] lastStatus = {"", ""};

    private Label timerLabel = new Label("0:00.0");
    private Label countdownLabel = new Label();
    private Label controlsLabel = new Label("P1:  W A S D        P2:  ARROW KEYS        M = SOUND ON/OFF");
    private String lastCountdownText = "";

    private Rectangle dimmer;
    private VBox endBox;
    private Label winnerLabel = new Label();
    private Label totalTimeLabel = new Label();
    private boolean endShown = false;

    private boolean[] wasBoosting = new boolean[2];
    private boolean[] wasLocked = new boolean[2];
    private boolean[] wasHit = new boolean[2];
    private int lastNumber = 4;

    private long lastTime = 0;
    private double extraTime = 0;

    public RaceScreen(Stage stage, Vehicle car1, Vehicle car2, int laps) {
        this.stage = stage;
        this.car1 = car1;
        this.car2 = car2;
        this.laps = laps;

        race = new Race(car1, car2, laps);
        view = new WorldView(race.getTrack(), car1, car2);
        view.setFitZoom(Math.min(TRACK_W / Track.WIDTH, TRACK_H / Track.HEIGHT));

        // soft neon glow around the track
        Rectangle trackGlow = new Rectangle(HUD_W, 0, TRACK_W, TRACK_H);
        trackGlow.setFill(Color.web("#2e7d32"));
        trackGlow.setEffect(new DropShadow(30, Color.web("#7c4dff")));
        Pane trackArea = makeTrackArea(view);

        VBox hud1 = makeHud(0, car1, 8);
        VBox hud2 = makeHud(1, car2, HUD_W + TRACK_W + 8);
        VBox keys1 = makeControlsCard(0, new String[]{"W", "A", "S", "D"}, 8);
        VBox keys2 = makeControlsCard(1, new String[]{"↑", "←", "↓", "→"}, HUD_W + TRACK_W + 8);

        countdownLabel.setPrefWidth(TRACK_W);
        countdownLabel.setLayoutX(HUD_W);
        countdownLabel.setAlignment(Pos.CENTER);
        countdownLabel.setLayoutY(150);
        countdownLabel.setMouseTransparent(true);

        controlsLabel.setLayoutY(360);
        controlsLabel.setMouseTransparent(true);
        controlsLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;"
                + "-fx-background-color: rgba(8,4,24,0.8); -fx-background-radius: 20; -fx-padding: 8 22 8 22;"
                + "-fx-border-color: #7c4dff; -fx-border-radius: 20; -fx-border-width: 2;");
        controlsLabel.widthProperty().addListener((obs, oldValue, newValue)
                -> controlsLabel.setLayoutX(HUD_W + (TRACK_W - newValue.doubleValue()) / 2));

        makeEndBox();

        Pane content = new Pane(trackGlow, trackArea, hud1, hud2, keys1, keys2, makeBottomBar(),
                controlsLabel, countdownLabel, dimmer, endBox);
        content.setStyle("-fx-background-color: linear-gradient(to bottom, #1a0f3d, #0b0f1a);");
        scene = new Scene(FitToWindow.wrap(content, SCENE_W, SCENE_H), SCENE_W, SCENE_H);

        scene.setOnKeyPressed(e -> {
            pressedKeys.add(e.getCode());
            if (e.getCode() == KeyCode.M) {
                Sounds.toggleMute();
            }
        });
        scene.setOnKeyReleased(e -> pressedKeys.remove(e.getCode()));

        loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                    return;
                }
                extraTime = extraTime + (now - lastTime) / 1000000000.0;
                lastTime = now;
                if (extraTime > 0.25) {
                    extraTime = 0.25;
                }
                while (extraTime >= Race.DT) {
                    race.update(getKeys(KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D),
                            getKeys(KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT));
                    extraTime = extraTime - Race.DT;
                }
                refresh();
            }
        };
        loop.start();

        Sounds.playMusic("menu_music.mp3", 0.4);
        Sounds.startEngines();
    }

    public Scene getScene() {
        return scene;
    }

    private Pane makeTrackArea(WorldView view) {
        Pane area = new Pane(view.getWorld());
        area.setMinSize(TRACK_W, TRACK_H);
        area.setPrefSize(TRACK_W, TRACK_H);
        area.setMaxSize(TRACK_W, TRACK_H);
        area.setLayoutX(HUD_W);
        area.setStyle("-fx-background-color: #2e7d32;");
        area.setClip(new Rectangle(TRACK_W, TRACK_H));
        return area;
    }

    private boolean[] getKeys(KeyCode forward, KeyCode back, KeyCode left, KeyCode right) {
        boolean[] keys = new boolean[4];
        keys[0] = pressedKeys.contains(forward);
        keys[1] = pressedKeys.contains(back);
        keys[2] = pressedKeys.contains(left);
        keys[3] = pressedKeys.contains(right);
        return keys;
    }

    private Label text(String value, String color, int size) {
        Label label = new Label(value);
        label.setStyle("-fx-text-fill: " + color + "; -fx-font-size: " + size + "px; -fx-font-weight: bold;");
        return label;
    }

    private Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }

    private VBox makeHud(int i, Vehicle car, double x) {
        String color = PLAYER_COLORS[i];

        // header: player name and race position
        positionLabels[i] = text("1ST", "#1a0f3d", 13);
        HBox header = new HBox(text("PLAYER " + (i + 1), color, 17), spacer(), positionLabels[i]);
        header.setAlignment(Pos.CENTER_LEFT);

        // the chosen car, in the chosen colour
        ImageView carImage = new ImageView(new Image(
                getClass().getResourceAsStream("/racinggame/images/show_" + car.getImageName())));
        carImage.setFitWidth(140);
        carImage.setPreserveRatio(true);
        ColorAdjust paint = new ColorAdjust(car.getColorHue(), car.getColorSaturation(), car.getColorBrightness(), 0);
        paint.setInput(new DropShadow(12, Color.web(color)));
        carImage.setEffect(paint);
        HBox imageRow = new HBox(carImage);
        imageRow.setAlignment(Pos.CENTER);

        Label name = text(car.getName().toUpperCase(), "white", 15);
        HBox nameRow = new HBox(name);
        nameRow.setAlignment(Pos.CENTER);

        // lap counter
        lapLabels[i] = text("1/" + laps, "white", 30);
        VBox lapBox = new VBox(-4, text("LAP", "#b39ddb", 11), lapLabels[i]);

        // one dot per checkpoint, plus a last one for the finish line
        int total = race.getTrack().getCheckpoints().size();
        checkpointDots[i] = new Circle[total + 1];
        HBox dots = new HBox(5);
        dots.setAlignment(Pos.CENTER_LEFT);
        for (int d = 0; d <= total; d++) {
            Circle dot = new Circle(d == total ? 7 : 5);
            dot.setStroke(Color.web(d == total ? "white" : color));
            dot.setStrokeWidth(1.5);
            checkpointDots[i][d] = dot;
            dots.getChildren().add(dot);
        }
        VBox checkpointBox = new VBox(3, text("CHECKPOINTS", "#b39ddb", 11), dots);

        // speed: big number and a green-to-red bar
        speedLabels[i] = text("0", "white", 30);
        HBox speedRow = new HBox(4, speedLabels[i], text("km/h", "#b39ddb", 12));
        speedRow.setAlignment(Pos.BASELINE_LEFT);
        Rectangle barBack = new Rectangle(SPEED_BAR_W, 10, Color.web("#2a1a4d"));
        barBack.setArcWidth(10);
        barBack.setArcHeight(10);
        speedFills[i] = new Rectangle(0, 10);
        speedFills[i].setArcWidth(10);
        speedFills[i].setArcHeight(10);
        speedFills[i].setFill(new LinearGradient(0, 0, SPEED_BAR_W, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#00e676")), new Stop(0.6, Color.web("#ffea00")), new Stop(1, Color.web("#ff1744"))));
        speedFills[i].setEffect(new DropShadow(8, Color.web("#ffea00", 0.6)));
        Pane bar = new Pane(barBack, speedFills[i]);
        VBox speedBox = new VBox(2, text("SPEED", "#b39ddb", 11), speedRow, bar);

        // BOOST! / NO CONTROL! / SLOWING DOWN pill
        statusLabels[i] = new Label();
        statusLabels[i].setVisible(false);
        HBox statusRow = new HBox(statusLabels[i]);
        statusRow.setAlignment(Pos.CENTER);
        statusRow.setMinHeight(26);

        VBox hud = new VBox(8, header, imageRow, nameRow, lapBox, checkpointBox, speedBox, statusRow);
        hud.setPadding(new Insets(10, 12, 10, 12));
        hud.setPrefWidth(HUD_W - 16);
        hud.setStyle(CARD_STYLE + color + ";");
        hud.setEffect(new DropShadow(18, Color.web(color, 0.8)));
        hud.setLayoutX(x);
        hud.setLayoutY(10);
        hud.setMouseTransparent(true);
        return hud;
    }

    private Label keyCap(String key, String color) {
        Label cap = new Label(key);
        cap.setMinSize(34, 30);
        cap.setAlignment(Pos.CENTER);
        cap.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;"
                + "-fx-background-color: linear-gradient(to bottom, #3a2a6d, #1a0f3d); -fx-background-radius: 6;"
                + "-fx-border-color: " + color + "; -fx-border-radius: 6; -fx-border-width: 1.5;");
        return cap;
    }

    // keys = up, left, down, right
    private VBox makeControlsCard(int i, String[] keys, double x) {
        String color = PLAYER_COLORS[i];
        HBox top = new HBox(keyCap(keys[0], color));
        top.setAlignment(Pos.CENTER);
        HBox bottom = new HBox(4, keyCap(keys[1], color), keyCap(keys[2], color), keyCap(keys[3], color));
        bottom.setAlignment(Pos.CENTER);
        HBox title = new HBox(text("CONTROLS", "#b39ddb", 11));
        title.setAlignment(Pos.CENTER);

        VBox card = new VBox(4, title, top, bottom);
        card.setPadding(new Insets(8, 12, 10, 12));
        card.setPrefWidth(HUD_W - 16);
        card.setStyle(CARD_STYLE + color + ";");
        card.setLayoutX(x);
        card.setLayoutY(TRACK_H - 112);
        card.setMouseTransparent(true);
        return card;
    }

    private HBox makeBottomBar() {
        timerLabel.setPrefWidth(150);
        timerLabel.setAlignment(Pos.CENTER);
        timerLabel.setStyle("-fx-text-fill: #00e5ff; -fx-font-family: 'Consolas', monospace;"
                + "-fx-font-size: 24px; -fx-font-weight: bold;"
                + "-fx-background-color: rgba(8,4,24,0.9); -fx-background-radius: 10;"
                + "-fx-border-color: #00e5ff; -fx-border-radius: 10; -fx-border-width: 2; -fx-padding: 1 10 1 10;");
        timerLabel.setEffect(new DropShadow(14, Color.web("#00e5ff")));

        Rectangle barrier = new Rectangle(24, 12, Color.web("#e53935"));
        barrier.setStroke(Color.WHITE);

        Rectangle bricks = new Rectangle(16, 16, Color.web("#b5502f"));
        bricks.setStroke(Color.web("#4e2012"));

        Rectangle pad = new Rectangle(24, 14, Color.web("#00bcd4"));
        pad.setStroke(Color.WHITE);

        Ellipse oil = new Ellipse(12, 8);
        oil.setFill(Color.web("#111111"));
        oil.setStroke(Color.web("#7e57c2"));
        oil.setStrokeWidth(2);

        HBox pill = new HBox(8, barrier, bricks, legendText("RED BARRIER = speed bump / BRICKS = blocks the road"),
                pad, legendText("BLUE PAD = speed boost " + Boost.DURATION + " sec"),
                oil, legendText("OIL = no control"));
        pill.setAlignment(Pos.CENTER);
        pill.setPadding(new Insets(5, 14, 5, 14));
        pill.setStyle("-fx-background-color: rgba(8,4,24,0.85); -fx-background-radius: 16;"
                + "-fx-border-color: rgba(124,77,255,0.7); -fx-border-radius: 16; -fx-border-width: 1.5;");

        HBox row = new HBox(20, timerLabel, pill);
        row.setAlignment(Pos.CENTER);
        row.setPrefSize(SCENE_W, BAR_H);
        row.setLayoutY(TRACK_H);
        row.setMouseTransparent(true);
        return row;
    }

    private Label legendText(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");
        return label;
    }

    private Button fancyButton(String text, String gradient, String glow) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: " + gradient + "; -fx-text-fill: white;"
                + "-fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 12;"
                + "-fx-padding: 8 26 8 26; -fx-cursor: hand;");
        button.setEffect(new DropShadow(16, Color.web(glow)));
        return button;
    }

    private void makeEndBox() {
        dimmer = new Rectangle(SCENE_W, SCENE_H, Color.web("#000000", 0.55));
        dimmer.setVisible(false);

        Label title = new Label("WINNER!");
        title.setStyle("-fx-text-fill: linear-gradient(to bottom, #fff59d, #ffb300);"
                + "-fx-font-size: 54px; -fx-font-weight: bold;");
        title.setEffect(new DropShadow(25, Color.web("#ffb300")));
        totalTimeLabel.setStyle("-fx-text-fill: #00e5ff; -fx-font-size: 20px; -fx-font-weight: bold;"
                + "-fx-font-family: 'Consolas', monospace;");

        Button restart = fancyButton("RESTART", "linear-gradient(#ffb300, #ff6d00)", "#ff6d00");
        restart.setOnAction(e -> {
            loop.stop();
            Sounds.stopEngines();
            RaceScreen again = new RaceScreen(stage, car1, car2, laps);
            stage.setScene(again.getScene());
        });

        Button menu = fancyButton("BACK TO MENU", "linear-gradient(#7c4dff, #4527a0)", "#7c4dff");
        menu.setOnAction(e -> {
            loop.stop();
            Sounds.stopEngines();
            Sounds.playMusic("menu_music.mp3", 0.5);
            SelectScreen select = new SelectScreen(stage);
            stage.setScene(select.getScene());
            SelectScreen.fitWindow(stage);
        });

        HBox buttons = new HBox(16, restart, menu);
        buttons.setAlignment(Pos.CENTER);

        endBox = new VBox(14, title, winnerLabel, totalTimeLabel, buttons);
        endBox.setAlignment(Pos.CENTER);
        endBox.setPrefWidth(480);
        endBox.setLayoutX((SCENE_W - 480) / 2);
        endBox.setLayoutY(150);
        endBox.setPadding(new Insets(28));
        endBox.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(40,20,90,0.96), rgba(8,4,24,0.96));"
                + "-fx-background-radius: 20; -fx-border-color: #ffb300; -fx-border-radius: 20; -fx-border-width: 3;");
        endBox.setEffect(new DropShadow(40, Color.web("#ffb300", 0.7)));
        endBox.setVisible(false);
    }

    private void pop(javafx.scene.Node node, double from) {
        ScaleTransition pop = new ScaleTransition(Duration.millis(260), node);
        pop.setFromX(from);
        pop.setFromY(from);
        pop.setToX(1);
        pop.setToY(1);
        pop.play();
    }

    private void showStatus(int i, String status, String color) {
        if (status.equals(lastStatus[i])) {
            return;
        }
        lastStatus[i] = status;
        statusLabels[i].setVisible(!status.isEmpty());
        if (!status.isEmpty()) {
            statusLabels[i].setText(status);
            statusLabels[i].setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;"
                    + "-fx-background-color: " + color + "; -fx-background-radius: 12; -fx-padding: 3 12 3 12;");
            statusLabels[i].setEffect(new DropShadow(12, Color.web(color)));
            pop(statusLabels[i], 1.4);
        }
    }

    private void refresh() {
        view.update(race, true, 0, TRACK_W / 2, TRACK_H / 2);

        int totalCheckpoints = race.getTrack().getCheckpoints().size();
        for (int i = 0; i < 2; i++) {
            Vehicle v = race.getCar(i);
            String color = PLAYER_COLORS[i];

            boolean done = v.getLap() >= laps;
            lapLabels[i].setText(done ? "DONE" : (v.getLap() + 1) + "/" + laps);

            for (int d = 0; d <= totalCheckpoints; d++) {
                boolean passed = done || d < v.getCheckpointIndex();
                boolean next = !done && d == v.getCheckpointIndex();
                Color fill = passed ? Color.web(d == totalCheckpoints ? "white" : color)
                        : next ? Color.web(color, 0.35) : Color.TRANSPARENT;
                checkpointDots[i][d].setFill(fill);
            }

            if (race.getPosition(i) == 1) {
                positionLabels[i].setText("1ST");
                positionLabels[i].setStyle("-fx-text-fill: #1a0f3d; -fx-font-size: 13px; -fx-font-weight: bold;"
                        + "-fx-background-color: linear-gradient(#fff59d, #ffb300); -fx-background-radius: 8; -fx-padding: 1 7 1 7;");
            } else {
                positionLabels[i].setText("2ND");
                positionLabels[i].setStyle("-fx-text-fill: #1a0f3d; -fx-font-size: 13px; -fx-font-weight: bold;"
                        + "-fx-background-color: linear-gradient(#eceff1, #90a4ae); -fx-background-radius: 8; -fx-padding: 1 7 1 7;");
            }

            speedLabels[i].setText(String.valueOf(Math.round(Math.abs(v.getSpeed()) * 25)));
            speedFills[i].setWidth(SPEED_BAR_W * Math.min(1.0, Math.abs(v.getSpeed()) / (v.getMaxSpeed() * Vehicle.BOOST_FACTOR)));

            Sounds.updateEngine(i, Math.abs(v.getSpeed()) / v.getMaxSpeed());
            if (v.isBoosting() && !wasBoosting[i]) {
                Sounds.play("boost.wav");
            }
            if (v.isControlLocked() && !wasLocked[i]) {
                Sounds.play("oil.wav");
            }
            if (v.isHit() && !wasHit[i]) {
                Sounds.play("hit.wav");
            }
            wasBoosting[i] = v.isBoosting();
            wasLocked[i] = v.isControlLocked();
            wasHit[i] = v.isHit();

            if (v.isBoosting()) {
                showStatus(i, "BOOST!", "#00b8d4");
            } else if (v.isControlLocked()) {
                showStatus(i, "NO CONTROL!", "#7c4dff");
            } else if (v.isSlowed()) {
                showStatus(i, "SLOWING DOWN", "#ff6d00");
            } else {
                showStatus(i, "", "");
            }
        }

        timerLabel.setText(formatTime(race.getRaceTime()));

        if (race.getCountdown() > 0) {
            int number = (int) Math.ceil(race.getCountdown());
            showCountdown(String.valueOf(number), number == 3 ? "#ff1744" : number == 2 ? "#ff9100" : "#ffea00");
            if (number != lastNumber) {
                lastNumber = number;
                Sounds.play("beep.wav");
            }
            controlsLabel.setVisible(true);
        } else if (race.getRaceTime() < 0.8) {
            showCountdown("GO!", "#00e676");
            if (lastNumber != 0) {
                lastNumber = 0;
                Sounds.play("go.wav");
            }
            controlsLabel.setVisible(false);
        } else {
            countdownLabel.setVisible(false);
            controlsLabel.setVisible(false);
        }

        if (race.isFinished() && !endShown) {
            endShown = true;
            Sounds.stopEngines();
            Sounds.stopMusic();
            Sounds.play("win.wav");
            int winner = race.getWinnerIndex();
            winnerLabel.setText("PLAYER " + (winner + 1) + "  •  " + race.getCar(winner).getName().toUpperCase());
            winnerLabel.setStyle("-fx-text-fill: " + PLAYER_COLORS[winner] + "; -fx-font-size: 24px; -fx-font-weight: bold;");
            winnerLabel.setEffect(new DropShadow(12, Color.web(PLAYER_COLORS[winner])));
            totalTimeLabel.setText("TOTAL TIME  " + formatTime(race.getRaceTime()));
            dimmer.setVisible(true);
            dimmer.toFront();
            endBox.setVisible(true);
            endBox.toFront();
            pop(endBox, 0.6);
        }
    }

    private void showCountdown(String value, String color) {
        countdownLabel.setVisible(true);
        if (value.equals(lastCountdownText)) {
            return;
        }
        lastCountdownText = value;
        countdownLabel.setText(value);
        countdownLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 140px; -fx-font-weight: bold;");
        DropShadow glow = new DropShadow(40, Color.web(color));
        glow.setInput(new DropShadow(8, Color.BLACK));
        countdownLabel.setEffect(glow);
        pop(countdownLabel, 1.8);
    }

    private String formatTime(double t) {
        int minutes = (int) (t / 60);
        double seconds = t - minutes * 60;
        return String.format(Locale.US, "%d:%04.1f", minutes, seconds);
    }
}
