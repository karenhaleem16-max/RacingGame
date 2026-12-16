package racinggame.game;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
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

    private Stage stage;
    private Vehicle car1;
    private Vehicle car2;
    private int laps;

    private Race race;
    private Scene scene;
    private AnimationTimer loop;
    private Set<KeyCode> pressedKeys = new HashSet<>();

    private WorldView view;

    private VBox[] huds = new VBox[2];
    private Label[] nameLabels = new Label[2];
    private Label[] lapLabels = new Label[2];
    private Label[] checkpointLabels = new Label[2];
    private Label[] speedLabels = new Label[2];
    private Label[] statusLabels = new Label[2];
    private ProgressBar[] speedBars = new ProgressBar[2];

    private Label timerLabel = new Label("0:00.0");
    private Label countdownLabel = new Label();
    private Label controlsLabel = new Label("P1:  W A S D          P2:  ARROW KEYS          M = SOUND ON/OFF");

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
        Pane trackArea = makeTrackArea(view);

        huds[0] = makeHud(0, "PLAYER 1", "#ff1744", 8);
        huds[1] = makeHud(1, "PLAYER 2", "#2979ff", HUD_W + TRACK_W + 8);

        timerLabel.setPrefWidth(140);
        timerLabel.setAlignment(Pos.CENTER);
        timerLabel.setStyle("-fx-background-color: black; -fx-text-fill: white;"
                + "-fx-font-size: 22px; -fx-font-weight: bold; -fx-padding: 4;");

        countdownLabel.setPrefWidth(SCENE_W);
        countdownLabel.setAlignment(Pos.CENTER);
        countdownLabel.setLayoutY(130);
        countdownLabel.setMouseTransparent(true);
        countdownLabel.setStyle("-fx-text-fill: white; -fx-font-size: 120px; -fx-font-weight: bold;");
        countdownLabel.setEffect(new DropShadow(20, Color.BLACK));

        controlsLabel.setPrefWidth(SCENE_W);
        controlsLabel.setAlignment(Pos.CENTER);
        controlsLabel.setLayoutY(330);
        controlsLabel.setMouseTransparent(true);
        controlsLabel.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        controlsLabel.setEffect(new DropShadow(10, Color.BLACK));

        makeEndBox();

        Pane content = new Pane(trackArea, huds[0], huds[1], makeBottomBar(),
                controlsLabel, countdownLabel, endBox);
        content.setStyle("-fx-background-color: #0b0f1a;");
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

    private VBox makeHud(int i, String title, String color, double x) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 16px; -fx-font-weight: bold;");

        String whiteText = "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;";
        nameLabels[i] = new Label();
        nameLabels[i].setStyle(whiteText);
        lapLabels[i] = new Label();
        lapLabels[i].setStyle(whiteText);
        checkpointLabels[i] = new Label();
        checkpointLabels[i].setStyle("-fx-text-fill: #b0bec5; -fx-font-size: 12px; -fx-font-weight: bold;");
        speedLabels[i] = new Label();
        speedLabels[i].setStyle(whiteText);
        statusLabels[i] = new Label(" ");
        statusLabels[i].setStyle("-fx-text-fill: yellow; -fx-font-size: 13px; -fx-font-weight: bold;");
        speedBars[i] = new ProgressBar(0);
        speedBars[i].setPrefWidth(150);

        VBox hud = new VBox(3, titleLabel, nameLabels[i], lapLabels[i], checkpointLabels[i],
                speedLabels[i], speedBars[i], statusLabels[i]);
        hud.setPadding(new Insets(8, 12, 8, 12));
        hud.setPrefWidth(HUD_W - 16);
        hud.setStyle("-fx-background-color: rgba(0,0,0,0.6); -fx-border-color: " + color + ";"
                + "-fx-border-width: 2;");
        hud.setLayoutX(x);
        hud.setLayoutY(10);
        hud.setMouseTransparent(true);
        return hud;
    }

    private HBox makeBottomBar() {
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
        pill.setPadding(new Insets(6, 14, 6, 14));
        pill.setStyle("-fx-background-color: rgba(0,0,0,0.7); -fx-background-radius: 10;");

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

    private void makeEndBox() {
        Label title = new Label("WINNER!");
        title.setStyle("-fx-text-fill: gold; -fx-font-size: 44px; -fx-font-weight: bold;");
        winnerLabel.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        totalTimeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");

        String buttonStyle = "-fx-background-color: orange; -fx-text-fill: white;"
                + "-fx-font-size: 16px; -fx-font-weight: bold;";

        Button restart = new Button("RESTART");
        restart.setStyle(buttonStyle);
        restart.setOnAction(e -> {
            loop.stop();
            Sounds.stopEngines();
            RaceScreen again = new RaceScreen(stage, car1, car2, laps);
            stage.setScene(again.getScene());
        });

        Button menu = new Button("BACK TO MENU");
        menu.setStyle(buttonStyle);
        menu.setOnAction(e -> {
            loop.stop();
            Sounds.stopEngines();
            Sounds.playMusic("menu_music.mp3", 0.5);
            SelectScreen select = new SelectScreen(stage);
            stage.setScene(select.getScene());
            SelectScreen.fitWindow(stage);
        });

        HBox buttons = new HBox(15, restart, menu);
        buttons.setAlignment(Pos.CENTER);

        endBox = new VBox(14, title, winnerLabel, totalTimeLabel, buttons);
        endBox.setAlignment(Pos.CENTER);
        endBox.setPrefWidth(440);
        endBox.setLayoutX((SCENE_W - 440) / 2);
        endBox.setLayoutY(170);
        endBox.setPadding(new Insets(25));
        endBox.setStyle("-fx-background-color: rgba(0,0,0,0.85); -fx-border-color: gold;"
                + "-fx-border-width: 3;");
        endBox.setVisible(false);
    }

    private void refresh() {
        view.update(race, true, 0, TRACK_W / 2, TRACK_H / 2);

        int totalCheckpoints = race.getTrack().getCheckpoints().size();
        for (int i = 0; i < 2; i++) {
            Vehicle v = race.getCar(i);
            nameLabels[i].setText(v.getName().toUpperCase());

            if (v.getLap() >= laps) {
                lapLabels[i].setText("FINISHED!");
                checkpointLabels[i].setText(" ");
            } else {
                lapLabels[i].setText("LAP " + (v.getLap() + 1) + "/" + laps);
                if (v.getCheckpointIndex() >= totalCheckpoints) {
                    checkpointLabels[i].setText("GO TO THE FINISH LINE");
                } else {
                    checkpointLabels[i].setText("CHECKPOINT " + v.getCheckpointIndex() + "/" + totalCheckpoints);
                }
            }

            speedLabels[i].setText(Math.round(Math.abs(v.getSpeed()) * 25) + " km/h");
            speedBars[i].setProgress(Math.min(1.0, Math.abs(v.getSpeed()) / (v.getMaxSpeed() * Vehicle.BOOST_FACTOR)));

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
                statusLabels[i].setText("BOOST!");
            } else if (v.isControlLocked()) {
                statusLabels[i].setText("NO CONTROL!");
            } else if (v.isSlowed()) {
                statusLabels[i].setText("SLOWING DOWN");
            } else {
                statusLabels[i].setText(" ");
            }
        }

        timerLabel.setText(formatTime(race.getRaceTime()));

        if (race.getCountdown() > 0) {
            int number = (int) Math.ceil(race.getCountdown());
            countdownLabel.setText(String.valueOf(number));
            if (number != lastNumber) {
                lastNumber = number;
                Sounds.play("beep.wav");
            }
            countdownLabel.setVisible(true);
            controlsLabel.setVisible(true);
        } else if (race.getRaceTime() < 0.8) {
            countdownLabel.setText("GO!");
            if (lastNumber != 0) {
                lastNumber = 0;
                Sounds.play("go.wav");
            }
            countdownLabel.setVisible(true);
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
            winnerLabel.setText("Player " + (winner + 1) + " - " + race.getCar(winner).getName());
            totalTimeLabel.setText("Total time: " + formatTime(race.getRaceTime()));
            endBox.setVisible(true);
            endBox.toFront();
        }
    }

    private String formatTime(double t) {
        int minutes = (int) (t / 60);
        double seconds = t - minutes * 60;
        return String.format(Locale.US, "%d:%04.1f", minutes, seconds);
    }
}