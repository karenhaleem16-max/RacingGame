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
        if (!v.isHit()) {
            v.registerHit();
            v.onCollision();
        }
    }

    @Override
    public boolean isSolid() {
        return true;
    }

    @Override
    public String getKind() {
        return kind;
    }
}