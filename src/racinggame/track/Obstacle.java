package racinggame.track;

import racinggame.model.Vehicle;

public class Obstacle extends TrackObject {

    private String kind;

    public Obstacle(double x, double y, double width, double height, String kind) {
        super(x, y, width, height);
        this.kind = kind;
    }

    @Override
    public void applyEffect(Vehicle v) {
        if (v.isHit()) {
            return;
        }
        if (isSolid()) {
            v.registerHit();
            v.onCollision();
        } else {
            v.onBump();
        }
    }

    @Override
    public boolean isSolid() {
        return kind.equals("BRICKS");
    }

    @Override
    public String getKind() {
        return kind;
    }
}