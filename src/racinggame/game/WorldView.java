package racinggame.game;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.CacheHint;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import racinggame.model.Vehicle;
import racinggame.track.Checkpoint;
import racinggame.track.Track;
import racinggame.track.TrackObject;

public class WorldView {

    private static final boolean ROTATE_CAMERA = true;
    private static final double CAMERA_LAG = 0.06;
    private static final boolean SHOW_CHECKPOINTS = false;
    private static final double ZOOM_ALL = 0.37;
    private static final double ZOOM_FOLLOW = 0.8;
    private static final double CAR_WIDTH = 100;
    private static final double EASE = 0.15;
    private static final int EASE_FRAMES = 25;

    private Track track;
    private Pane world = new Pane();
    private Group trackLayer = new Group();

    private Translate shift = new Translate();
    private Scale zoom = new Scale(ZOOM_ALL, ZOOM_ALL);
    private Rotate rotation = new Rotate();
    private Translate move = new Translate();

    private double camX;
    private double camY;
    private double camZoom = ZOOM_ALL;
    private double fitZoom = ZOOM_ALL;
    private double camRot;
    private double camScreenX;
    private double camScreenY;
    private boolean started = false;
    private boolean wasTogether = true;
    private int easeFrames = 0;

    private List<Node> objectNodes = new ArrayList<>();
    private ImageView[] carViews = new ImageView[2];
    private Circle[] rings = new Circle[2];

    private Group[] flames = new Group[2];
    private Polygon[] flameOuter = new Polygon[2];
    private Polygon[] flameInner = new Polygon[2];
    private Translate[] flameMove = new Translate[2];
    private Rotate[] flameTurn = new Rotate[2];

    public WorldView(Track track, Vehicle car1, Vehicle car2) {
        this.track = track;
        world.getChildren().add(trackLayer);
        drawTrack();
        trackLayer.setCache(true);
        trackLayer.setCacheHint(CacheHint.QUALITY);
        drawObjects();

        carViews[0] = makeCar(car1);
        carViews[1] = makeCar(car2);

        rings[0] = makeRing("#ff1744");
        rings[1] = makeRing("#2979ff");

        flames[0] = makeFlame(0);
        flames[1] = makeFlame(1);

        world.getChildren().addAll(rings[0], rings[1], flames[0], flames[1], carViews[0], carViews[1]);
        world.getTransforms().addAll(shift, zoom, rotation, move);
    }

    private Rectangle roundedRect(double left, double top, double right, double bottom, double radius) {
        Rectangle rect = new Rectangle(left, top, right - left, bottom - top);
        rect.setArcWidth(radius * 2);
        rect.setArcHeight(radius * 2);
        return rect;
    }

    private void drawWall(double left, double top, double right, double bottom, double radius) {
        Rectangle red = roundedRect(left, top, right, bottom, radius);
        red.setFill(Color.TRANSPARENT);
        red.setStroke(Color.RED);
        red.setStrokeWidth(16);

        Rectangle white = roundedRect(left, top, right, bottom, radius);
        white.setFill(Color.TRANSPARENT);
        white.setStroke(Color.WHITE);
        white.setStrokeWidth(16);
        white.getStrokeDashArray().addAll(40.0, 40.0);

        trackLayer.getChildren().addAll(red, white);
    }

    private void drawArrow(double x, double y, double angle) {
        Polygon arrow = new Polygon(-80, -30, 10, -30, 10, -70, 80, 0, 10, 70, 10, 30, -80, 30);
        arrow.setFill(Color.web("#ffffff", 0.5));
        arrow.setTranslateX(x);
        arrow.setTranslateY(y);
        arrow.setRotate(angle);
        trackLayer.getChildren().add(arrow);
    }

    private void drawTrack() {
        Rectangle grass = new Rectangle(0, 0, Track.WIDTH, Track.HEIGHT);
        grass.setFill(Color.web("#2e7d32"));
        trackLayer.getChildren().add(grass);

        for (double sx = 0; sx < Track.WIDTH; sx += 160) {
            Rectangle stripe = new Rectangle(sx, 0, 80, Track.HEIGHT);
            stripe.setFill(Color.web("#388e3c"));
            trackLayer.getChildren().add(stripe);
        }

        Rectangle road = roundedRect(Track.OUTER_LEFT, Track.OUTER_TOP,
                Track.OUTER_RIGHT, Track.OUTER_BOTTOM, Track.OUTER_RADIUS);
        road.setFill(Color.web("#37474f"));
        trackLayer.getChildren().add(road);

        double half = (Track.INNER_LEFT - Track.OUTER_LEFT) / 2;
        Rectangle middle = roundedRect(Track.OUTER_LEFT + half, Track.OUTER_TOP + half,
                Track.OUTER_RIGHT - half, Track.OUTER_BOTTOM - half, Track.INNER_RADIUS + half);
        middle.setFill(Color.TRANSPARENT);
        middle.setStroke(Color.web("#ffffff", 0.6));
        middle.setStrokeWidth(6);
        middle.getStrokeDashArray().addAll(40.0, 40.0);
        trackLayer.getChildren().add(middle);

        Rectangle islandBase = roundedRect(Track.INNER_LEFT, Track.INNER_TOP,
                Track.INNER_RIGHT, Track.INNER_BOTTOM, Track.INNER_RADIUS);
        islandBase.setFill(Color.web("#2e7d32"));
        trackLayer.getChildren().add(islandBase);

        Group islandStripes = new Group();
        for (double sx = Track.INNER_LEFT; sx < Track.INNER_RIGHT; sx += 160) {
            Rectangle stripe = new Rectangle(sx, Track.INNER_TOP, 80, Track.INNER_BOTTOM - Track.INNER_TOP);
            stripe.setFill(Color.web("#388e3c"));
            islandStripes.getChildren().add(stripe);
        }
        islandStripes.setClip(roundedRect(Track.INNER_LEFT, Track.INNER_TOP,
                Track.INNER_RIGHT, Track.INNER_BOTTOM, Track.INNER_RADIUS));
        trackLayer.getChildren().add(islandStripes);

        drawArrow(950, 1370, 0);
        drawArrow(2170, 1100, -90);
        drawArrow(1550, 230, 180);
        drawArrow(230, 800, 90);

        drawWall(Track.OUTER_LEFT, Track.OUTER_TOP, Track.OUTER_RIGHT, Track.OUTER_BOTTOM, Track.OUTER_RADIUS);
        drawWall(Track.INNER_LEFT, Track.INNER_TOP, Track.INNER_RIGHT, Track.INNER_BOTTOM, Track.INNER_RADIUS);

        for (int p = 0; p < 2; p++) {
            Rectangle box = new Rectangle(track.getStartX(p) - 60, track.getStartY(p) - 32, 120, 64);
            box.setFill(Color.TRANSPARENT);
            box.setStroke(Color.web("#ffffff", 0.8));
            box.setStrokeWidth(5);
            box.getStrokeDashArray().addAll(30.0, 14.0);
            trackLayer.getChildren().add(box);
        }

        Checkpoint line = track.getFinishLine();
        int columns = (int) (line.getWidth() / 10);
        int rows = (int) (line.getHeight() / 10);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                Rectangle square = new Rectangle(line.getX() + col * 10, line.getY() + row * 10, 10, 10);
                if ((row + col) % 2 == 0) {
                    square.setFill(Color.WHITE);
                } else {
                    square.setFill(Color.BLACK);
                }
                trackLayer.getChildren().add(square);
            }
        }

        if (SHOW_CHECKPOINTS) {
            int number = 1;
            for (Checkpoint c : track.getCheckpoints()) {
                Rectangle box = new Rectangle(c.getX(), c.getY(), c.getWidth(), c.getHeight());
                box.setFill(Color.web("#ffeb3b", 0.45));

                Text label = new Text(c.getX() + c.getWidth() / 2 - 15, c.getY() + c.getHeight() / 2 + 20,
                        String.valueOf(number));
                label.setFont(Font.font(60));
                label.setFill(Color.BLACK);

                trackLayer.getChildren().addAll(box, label);
                number = number + 1;
            }
        }
    }

    private void drawObjects() {
        for (TrackObject object : track.getObjects()) {
            Node node;
            if (object.getKind().equals("BARRIER")) {
                node = makeBarrier(object);
            } else if (object.getKind().equals("BRICKS")) {
                node = makeBricks(object);
            } else if (object.getKind().equals("BOOST")) {
                node = makeBoostPad(object);
            } else {
                node = makeOil(object);
            }
            node.setCache(true);
            node.setCacheHint(CacheHint.QUALITY);
            objectNodes.add(node);
            world.getChildren().add(node);
        }
    }

    private Group makeBarrier(TrackObject object) {
        boolean horizontal = object.getWidth() >= object.getHeight();
        double length;
        if (horizontal) {
            length = object.getWidth();
        } else {
            length = object.getHeight();
        }
        int pieces = 6;
        double size = length / pieces;

        Group barrier = new Group();
        for (int i = 0; i < pieces; i++) {
            Rectangle part;
            if (horizontal) {
                part = new Rectangle(object.getX() + i * size, object.getY(), size, object.getHeight());
            } else {
                part = new Rectangle(object.getX(), object.getY() + i * size, object.getWidth(), size);
            }
            if (i % 2 == 0) {
                part.setFill(Color.web("#e53935"));
            } else {
                part.setFill(Color.WHITE);
            }
            barrier.getChildren().add(part);
        }

        Rectangle border = new Rectangle(object.getX(), object.getY(), object.getWidth(), object.getHeight());
        border.setFill(Color.TRANSPARENT);
        border.setStroke(Color.web("#212121"));
        border.setStrokeWidth(4);
        barrier.getChildren().add(border);

        barrier.setEffect(new DropShadow(10, Color.BLACK));
        return barrier;
    }

    private Group makeBricks(TrackObject object) {
        double x = object.getX();
        double y = object.getY();
        double w = object.getWidth();
        double h = object.getHeight();

        Rectangle base = new Rectangle(x, y, w, h);
        base.setFill(Color.web("#b5502f"));
        base.setStroke(Color.web("#4e2012"));
        base.setStrokeWidth(4);

        Group bricks = new Group(base);
        int rows = 4;
        double rowHeight = h / rows;
        for (int row = 0; row < rows; row++) {
            if (row > 0) {
                bricks.getChildren().add(new Rectangle(x, y + row * rowHeight - 1.5, w, 3));
            }
            if (row % 2 == 0) {
                bricks.getChildren().add(new Rectangle(x + w * 0.5 - 1.5, y + row * rowHeight, 3, rowHeight));
            } else {
                bricks.getChildren().add(new Rectangle(x + w * 0.25 - 1.5, y + row * rowHeight, 3, rowHeight));
                bricks.getChildren().add(new Rectangle(x + w * 0.75 - 1.5, y + row * rowHeight, 3, rowHeight));
            }
        }
        for (Node part : bricks.getChildren()) {
            if (part != base) {
                ((Rectangle) part).setFill(Color.web("#4e2012"));
            }
        }

        bricks.setEffect(new DropShadow(10, Color.BLACK));
        return bricks;
    }

    private Group makeBoostPad(TrackObject object) {
        double cx = object.getX() + object.getWidth() / 2;
        double cy = object.getY() + object.getHeight() / 2;

        Rectangle pad = new Rectangle(object.getX(), object.getY(), object.getWidth(), object.getHeight());
        pad.setArcWidth(24);
        pad.setArcHeight(24);
        pad.setFill(Color.web("#00bcd4"));
        pad.setStroke(Color.WHITE);
        pad.setStrokeWidth(4);

        Polygon bolt = new Polygon(
                cx - 6, cy - 26,
                cx + 10, cy - 26,
                cx + 2, cy - 6,
                cx + 14, cy - 6,
                cx - 8, cy + 26,
                cx - 2, cy + 2,
                cx - 14, cy + 2);
        bolt.setFill(Color.GOLD);

        Group boost = new Group(pad, bolt);
        boost.setEffect(new DropShadow(20, Color.CYAN));
        return boost;
    }

    private Group makeOil(TrackObject object) {
        double cx = object.getX() + object.getWidth() / 2;
        double cy = object.getY() + object.getHeight() / 2;
        double w = object.getWidth();
        double h = object.getHeight();

        Ellipse puddle = new Ellipse(cx, cy, w / 2, h / 2.3);
        puddle.setFill(Color.web("#111111"));
        puddle.setStroke(Color.web("#5e35b1"));
        puddle.setStrokeWidth(4);

        Ellipse shine = new Ellipse(cx - w * 0.12, cy - h * 0.1, w * 0.25, h * 0.12);
        shine.setFill(Color.web("#7e57c2", 0.6));

        Circle drop = new Circle(cx + w * 0.35, cy + h * 0.32, w * 0.07, Color.web("#111111"));

        return new Group(puddle, shine, drop);
    }

    private ImageView makeCar(Vehicle car) {
        Image image = new Image(getClass().getResourceAsStream("/racinggame/images/" + car.getImageName()));
        ImageView view = new ImageView(image);
        view.setPreserveRatio(true);
        view.setFitWidth(CAR_WIDTH);

        ColorAdjust color = new ColorAdjust();
        color.setHue(car.getColorHue());
        color.setSaturation(car.getColorSaturation());
        color.setBrightness(car.getColorBrightness());
        color.setInput(new DropShadow(18, 6, 6, Color.web("#000000", 0.6)));
        view.setEffect(color);

        return view;
    }

    private Circle makeRing(String color) {
        Circle ring = new Circle(0, 0, 50);
        ring.setFill(Color.TRANSPARENT);
        ring.setStroke(Color.web(color));
        ring.setStrokeWidth(8);
        return ring;
    }

    private Group makeFlame(int index) {
        flameOuter[index] = new Polygon(-40, -16, -40, 16, -110, 0);
        flameOuter[index].setFill(Color.web("#ff6d00"));

        flameInner[index] = new Polygon(-40, -8, -40, 8, -85, 0);
        flameInner[index].setFill(Color.web("#ffee58"));

        Group flame = new Group(flameOuter[index], flameInner[index]);
        flame.setEffect(new DropShadow(14, Color.web("#ff9100")));

        flameMove[index] = new Translate();
        flameTurn[index] = new Rotate();
        flame.getTransforms().addAll(flameMove[index], flameTurn[index]);
        flame.setVisible(false);
        return flame;
    }

    private double wrap(double angle) {
        while (angle > 180) {
            angle = angle - 360;
        }
        while (angle < -180) {
            angle = angle + 360;
        }
        return angle;
    }

    public void update(Race race, boolean together, int player, double screenX, double screenY) {
        for (int i = 0; i < 2; i++) {
            Vehicle car = race.getCar(i);
            double halfHeight = carViews[i].getLayoutBounds().getHeight() / 2;
            carViews[i].setTranslateX(car.getX() - CAR_WIDTH / 2);
            carViews[i].setTranslateY(car.getY() - halfHeight);
            carViews[i].setRotate(car.getVisualAngle());
            rings[i].setCenterX(car.getX());
            rings[i].setCenterY(car.getY());

            flames[i].setVisible(car.isBoosting());
            if (car.isBoosting()) {
                flameMove[i].setX(car.getX());
                flameMove[i].setY(car.getY());
                flameTurn[i].setAngle(car.getVisualAngle());
                double length = 80 + Math.random() * 40;
                flameOuter[i].getPoints().setAll(-40.0, -16.0, -40.0, 16.0, -length, 0.0);
                flameInner[i].getPoints().setAll(-40.0, -8.0, -40.0, 8.0, -length * 0.75, 0.0);
            }
        }

        List<TrackObject> objects = track.getObjects();
        for (int i = 0; i < objects.size(); i++) {
            objectNodes.get(i).setVisible(objects.get(i).isActive());
        }

        double targetX;
        double targetY;
        double targetZoom;
        double targetRot;
        if (together) {
            targetX = Track.WIDTH / 2;
            targetY = Track.HEIGHT / 2;
            targetZoom = fitZoom;
            targetRot = 0;
        } else {
            Vehicle self = race.getCar(player);
            targetX = self.getX();
            targetY = self.getY();
            targetZoom = ZOOM_FOLLOW;
            if (self.isBoosting()) {
                targetZoom = ZOOM_FOLLOW * 0.82;
            }
            if (ROTATE_CAMERA) {
                targetRot = -90 - self.getHeading();
            } else {
                targetRot = 0;
            }
        }

        if (!started) {
            started = true;
            wasTogether = together;
            camX = targetX;
            camY = targetY;
            camZoom = targetZoom;
            camRot = targetRot;
            camScreenX = screenX;
            camScreenY = screenY;
        } else {
            if (together != wasTogether) {
                wasTogether = together;
                easeFrames = EASE_FRAMES;
            }

            if (easeFrames > 0) {
                easeFrames = easeFrames - 1;
                camX = camX + (targetX - camX) * EASE;
                camY = camY + (targetY - camY) * EASE;
                camZoom = camZoom + (targetZoom - camZoom) * EASE;
                camScreenX = camScreenX + (screenX - camScreenX) * EASE;
                camScreenY = camScreenY + (screenY - camScreenY) * EASE;
                camRot = camRot + wrap(targetRot - camRot) * EASE;
            } else {
                camX = targetX;
                camY = targetY;
                camScreenX = screenX;
                camScreenY = screenY;
                camZoom = camZoom + (targetZoom - camZoom) * 0.08;
                double speed = 1.0;
                if (!together) {
                    speed = CAMERA_LAG;
                }
                camRot = camRot + wrap(targetRot - camRot) * speed;
            }
        }

        move.setX(-camX);
        move.setY(-camY);
        zoom.setX(camZoom);
        zoom.setY(camZoom);
        rotation.setAngle(camRot);
        shift.setX(camScreenX);
        shift.setY(camScreenY);
    }

    public void setFitZoom(double fitZoom) {
        this.fitZoom = fitZoom;
    }

    public Pane getWorld() {
        return world;
    }
}