package racinggame.ui;

import javafx.animation.Animation;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import racinggame.game.RaceScreen;

public class SelectScreen {

    private static final double W = 960;
    private static final double H = 540;

    private Scene scene;

    public SelectScreen(Stage stage) {

       
        ImageView background = new ImageView(new Image(
                getClass().getResourceAsStream("/racinggame/images/background.png")));
        background.setPreserveRatio(true);
        background.setFitWidth(W);

        ScaleTransition zoom = new ScaleTransition(Duration.seconds(8), background);
        zoom.setToX(1.05);
        zoom.setToY(1.05);
        zoom.setAutoReverse(true);
        zoom.setCycleCount(Animation.INDEFINITE);
        zoom.play();

        PlayerPanel p1 = new PlayerPanel("PLAYER 1", "#ff1744");
        PlayerPanel p2 = new PlayerPanel("PLAYER 2", "#2979ff");

        
        p1.getCarBox().setLayoutX(235);
        p1.getCarBox().setLayoutY(300);
        p2.getCarBox().setLayoutX(485);
        p2.getCarBox().setLayoutY(300);

        p1.getInfoBox().setLayoutX(15);
        p1.getInfoBox().setLayoutY(205);
        p2.getInfoBox().setLayoutX(695);
        p2.getInfoBox().setLayoutY(205);

        
        Label lapsLabel = new Label("LAPS");
        lapsLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        ComboBox<Integer> lapsBox = new ComboBox<>();
        lapsBox.getItems().addAll(1, 3, 5);
        lapsBox.setValue(3);
        lapsBox.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button start = new Button("START RACE");
        start.setStyle("-fx-background-color: linear-gradient(#ffb300, #ff6d00); -fx-text-fill: white;"
                + "-fx-font-size: 20px; -fx-font-weight: bold; -fx-background-radius: 12;"
                + "-fx-padding: 8 40 8 40;");
        start.setEffect(new DropShadow(20, Color.web("#ff6d00")));
        start.setOnAction(e -> {
            int laps = lapsBox.getValue();
            RaceScreen race = new RaceScreen(stage, p1.getVehicle(), p2.getVehicle(), laps);
            stage.setScene(race.getScene());
            fitWindow(stage);
        });

        HBox startBar = new HBox(20, lapsLabel, lapsBox, start);
        startBar.setAlignment(Pos.CENTER);
        startBar.setPrefWidth(W);
        startBar.setLayoutY(478);

        Pane layer = new Pane();
        layer.getChildren().addAll(p1.getCarBox(), p2.getCarBox(),
                p1.getInfoBox(), p2.getInfoBox(), startBar);

        StackPane root = new StackPane(background, layer);
        root.setClip(new Rectangle(W, H));
        scene = new Scene(FitToWindow.wrap(root, W, H), W, H);
    }

    // Resize the window to the new screen's size, unless the player maximized it
    // or went full screen (the screen then scales itself to fill the window).
    public static void fitWindow(Stage stage) {
        if (!stage.isMaximized() && !stage.isFullScreen()) {
            stage.sizeToScene();
            stage.centerOnScreen();
        }
    }

    public Scene getScene() {
        return scene;
    }
}