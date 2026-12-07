package racinggame.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import racinggame.model.Bike;
import racinggame.model.Formula;
import racinggame.model.SportsCar;
import racinggame.model.Truck;
import racinggame.model.Vehicle;

public class PlayerPanel {

    private static final double BAR_W = 220;

    private String[] images = {"show_sportscar.png", "show_truck.png", "show_bike.png", "show_formula.png"};

    
    private double[] baseHues = {0, 0, 0, 220};

    private Color[] colors = {Color.RED, Color.ORANGE, Color.GOLD, Color.LIMEGREEN, Color.CYAN,
        Color.DODGERBLUE, Color.PURPLE, Color.HOTPINK, Color.WHITE, Color.BLACK};

    private String[] statNames = {"SPEED", "ACCEL", "HANDLING"};
    private String[] statColors = {"#00e5ff", "#ffea00", "#69f0ae"};
    private double[] statMax = {8.0, 0.2, 4.0};

    private int carIndex = 0;
    private int colorIndex = -1;   

    private StackPane carBox;
    private VBox infoBox;
    private ImageView carView;
    private Label nameLabel;
    private Label[] numbers = new Label[3];
    private Rectangle[] fills = new Rectangle[3];
    private Circle[] swatches = new Circle[10];
    private ColorAdjust adjust = new ColorAdjust();

    public PlayerPanel(String title, String titleColor) {

       
        carView = new ImageView();
        carView.setFitWidth(210);
        carView.setPreserveRatio(true);
        carView.setEffect(adjust);

        Ellipse glow = new Ellipse(100, 14);
        glow.setFill(Color.web(titleColor, 0.6));
        glow.setEffect(new GaussianBlur(14));
        StackPane.setAlignment(glow, Pos.BOTTOM_CENTER);
        StackPane.setMargin(glow, new Insets(0, 0, 6, 0));

        carBox = new StackPane(glow, carView);
        carBox.setMinSize(240, 150);
        carBox.setPrefSize(240, 150);
        carBox.setMaxSize(240, 150);

        TranslateTransition floating = new TranslateTransition(Duration.seconds(1.5), carView);
        floating.setByY(-8);
        floating.setAutoReverse(true);
        floating.setCycleCount(Animation.INDEFINITE);
        floating.play();

        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: " + titleColor + "; -fx-font-size: 20px; -fx-font-weight: bold;");

        nameLabel = new Label();
        nameLabel.setPrefWidth(110);
        nameLabel.setAlignment(Pos.CENTER);
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold;");

        String arrowStyle = "-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white;"
                + "-fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 8;";
        Button prev = new Button("<");
        prev.setStyle(arrowStyle);
        prev.setOnAction(e -> {
            carIndex = (carIndex + 3) % 4;
            colorIndex = -1;
            applyColor();
            showCar();
        });
        Button next = new Button(">");
        next.setStyle(arrowStyle);
        next.setOnAction(e -> {
            carIndex = (carIndex + 1) % 4;
            colorIndex = -1;
            applyColor();
            showCar();
        });
        HBox arrows = new HBox(10, prev, nameLabel, next);
        arrows.setAlignment(Pos.CENTER);

        FlowPane swatchBox = new FlowPane(8, 8);
        swatchBox.setPrefWrapLength(220);
        swatchBox.setAlignment(Pos.CENTER);
        for (int i = 0; i < colors.length; i++) {
            int index = i;
            Circle c = new Circle(11, colors[i]);
            c.setStroke(Color.web("#ffffff", 0.4));
            c.setStrokeWidth(2);
            c.setOnMouseClicked(e -> {
                colorIndex = index;
                applyColor();
            });
            swatches[i] = c;
            swatchBox.getChildren().add(c);
        }

        infoBox = new VBox(8, titleLabel, arrows, swatchBox, makeStat(0), makeStat(1), makeStat(2));
        infoBox.setAlignment(Pos.TOP_CENTER);
        infoBox.setPadding(new Insets(12, 14, 14, 14));
        infoBox.setMinWidth(250);
        infoBox.setPrefWidth(250);
        infoBox.setMaxWidth(250);
        infoBox.setStyle("-fx-background-color: rgba(8,4,24,0.72); -fx-background-radius: 14;"
                + "-fx-border-radius: 14; -fx-border-width: 2; -fx-border-color: " + titleColor + ";");
        infoBox.setEffect(new DropShadow(20, Color.web(titleColor)));

        applyColor();
        showCar();
    }

    
    private VBox makeStat(int i) {
        Label label = new Label(statNames[i]);
        label.setStyle("-fx-text-fill: #e0e0e0; -fx-font-size: 11px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        numbers[i] = new Label("0");
        numbers[i].setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        HBox top = new HBox(label, spacer, numbers[i]);

        Rectangle track = new Rectangle(BAR_W, 9);
        track.setArcWidth(9);
        track.setArcHeight(9);
        track.setFill(Color.web("#2a1a4d"));

        fills[i] = new Rectangle(0, 9);
        fills[i].setArcWidth(9);
        fills[i].setArcHeight(9);
        fills[i].setFill(Color.web(statColors[i]));

        Pane bar = new Pane(track, fills[i]);
        bar.setMinSize(BAR_W, 9);
        bar.setPrefSize(BAR_W, 9);
        bar.setMaxSize(BAR_W, 9);

        return new VBox(3, top, bar);
    }

    private Vehicle makeVehicle(int index) {
        if (index == 0) {
            return new SportsCar();
        } else if (index == 1) {
            return new Truck();
        } else if (index == 2) {
            return new Bike();
        } else {
            return new Formula();
        }
    }

    private void showCar() {
        Vehicle v = makeVehicle(carIndex);
        carView.setImage(new Image(getClass().getResourceAsStream("/racinggame/images/" + images[carIndex])));
        nameLabel.setText(v.getName().toUpperCase());

        double[] values = {v.getMaxSpeed(), v.getAcceleration(), v.getHandling()};
        for (int i = 0; i < 3; i++) {
            numbers[i].setText(String.valueOf(values[i]));
            Timeline grow = new Timeline(new KeyFrame(Duration.millis(400),
                    new KeyValue(fills[i].widthProperty(), BAR_W * values[i] / statMax[i])));
            grow.play();
        }

        FadeTransition fade = new FadeTransition(Duration.millis(300), carView);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

   
    private void applyColor() {
        adjust.setHue(0);
        adjust.setSaturation(0);
        adjust.setBrightness(0);

        if (colorIndex >= 0) {
            Color c = colors[colorIndex];
            if (c.equals(Color.WHITE)) {
                adjust.setSaturation(-1);
                adjust.setBrightness(0.45);
            } else if (c.equals(Color.BLACK)) {
                adjust.setSaturation(-1);
                adjust.setBrightness(-0.5);
            } else {
                double shift = c.getHue() - baseHues[carIndex];
                if (shift > 180) {
                    shift = shift - 360;
                }
                if (shift < -180) {
                    shift = shift + 360;
                }
                adjust.setHue(shift / 180.0);
            }
        }

        for (int i = 0; i < swatches.length; i++) {
            if (i == colorIndex) {
                swatches[i].setStroke(Color.WHITE);
                swatches[i].setStrokeWidth(4);
            } else {
                swatches[i].setStroke(Color.web("#ffffff", 0.4));
                swatches[i].setStrokeWidth(2);
            }
        }
    }

    
    public Vehicle getVehicle() {
        Vehicle v = makeVehicle(carIndex);
        v.setColor(adjust.getHue(), adjust.getSaturation(), adjust.getBrightness());
        return v;
    }

    public StackPane getCarBox() {
        return carBox;
    }

    public VBox getInfoBox() {
        return infoBox;
    }
}