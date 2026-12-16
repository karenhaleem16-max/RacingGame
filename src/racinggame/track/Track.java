package racinggame.track;

import java.util.ArrayList;
import java.util.List;

public class Track {

    public static final double WIDTH = 2400;
    public static final double HEIGHT = 1600;

    
    public static final double OUTER_LEFT = 100;
    public static final double OUTER_TOP = 100;
    public static final double OUTER_RIGHT = 2300;
    public static final double OUTER_BOTTOM = 1500;
    public static final double OUTER_RADIUS = 380;

    public static final double INNER_LEFT = 360;
    public static final double INNER_TOP = 360;
    public static final double INNER_RIGHT = 2040;
    public static final double INNER_BOTTOM = 1240;
    public static final double INNER_RADIUS = 120;

    private List<Checkpoint> checkpoints = new ArrayList<>();
    private List<TrackObject> objects = new ArrayList<>();
    private Checkpoint finishLine = new Checkpoint(1195, 1240, 20, 260);

    public Track() {
        
        checkpoints.add(new Checkpoint(1800, 1240, 40, 260));
        checkpoints.add(new Checkpoint(2040, 800, 260, 40));
        checkpoints.add(new Checkpoint(1700, 100, 40, 260));
        checkpoints.add(new Checkpoint(700, 100, 40, 260));
        checkpoints.add(new Checkpoint(100, 800, 260, 40));
        checkpoints.add(new Checkpoint(600, 1240, 40, 260));

        
        objects.add(new Obstacle(1500, 1240, 36, 120, "BARRIER"));
        objects.add(new Obstacle(2180, 950, 120, 36, "BARRIER"));
        objects.add(new Obstacle(1300, 240, 36, 120, "BARRIER"));
        objects.add(new Obstacle(100, 1000, 120, 36, "BARRIER"));

        
        objects.add(new Obstacle(900, 1400, 70, 70, "BRICKS"));
        objects.add(new Obstacle(800, 150, 70, 70, "BRICKS"));
        objects.add(new Obstacle(2200, 700, 70, 70, "BRICKS"));
        objects.add(new Obstacle(110, 850, 70, 70, "BRICKS"));

       
        objects.add(new Boost(1650, 1290));
        objects.add(new Boost(2140, 600));
        objects.add(new Boost(1100, 200));
        objects.add(new Boost(200, 600));

        
        // each oil spill sits on one side of the road so there is a clear lane past it
        objects.add(new OilSpill(1300, 1270));
        objects.add(new OilSpill(2060, 400));
        objects.add(new OilSpill(500, 120));
        objects.add(new OilSpill(120, 1100));
    }

    public boolean isOnRoad(double x, double y) {
        return isOnRoad(x, y, 0);
    }

    // margin keeps the point this far away from both walls (e.g. the painted kerb's width)
    public boolean isOnRoad(double x, double y, double margin) {
        return insideRounded(x, y, OUTER_LEFT + margin, OUTER_TOP + margin,
                        OUTER_RIGHT - margin, OUTER_BOTTOM - margin, OUTER_RADIUS - margin)
                && !insideRounded(x, y, INNER_LEFT - margin, INNER_TOP - margin,
                        INNER_RIGHT + margin, INNER_BOTTOM + margin, INNER_RADIUS + margin);
    }

    private boolean insideRounded(double x, double y, double l, double t, double r, double b, double radius) {
        if (x < l || x > r || y < t || y > b) {
            return false;
        }
        double cx = Math.max(l + radius, Math.min(x, r - radius));
        double cy = Math.max(t + radius, Math.min(y, b - radius));
        double dx = x - cx;
        double dy = y - cy;
        return dx * dx + dy * dy <= radius * radius;
    }

    public double getStartX(int player) {
        return player == 0 ? 1080 : 1020;
    }

    public double getStartY(int player) {
        return player == 0 ? 1305 : 1435;
    }

    public double getStartHeading() {
        return 0;
    }

    public List<Checkpoint> getCheckpoints() {
        return checkpoints;
    }

    public List<TrackObject> getObjects() {
        return objects;
    }

    public Checkpoint getFinishLine() {
        return finishLine;
    }
}