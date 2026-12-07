package racinggame.track;

import racinggame.model.Vehicle;

public abstract class TrackObject {

    private static final double VEHICLE_RADIUS = 15;

    private double x;
    private double y;
    private double width;
    private double height;
    private boolean active = true;

    public TrackObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    
    public abstract void applyEffect(Vehicle v);

    
    public abstract String getKind();

    
    public boolean isSolid() {
        return false;
    }

    public boolean touches(Vehicle v) {
        return active
                && v.getX() > x - VEHICLE_RADIUS && v.getX() < x + width + VEHICLE_RADIUS
                && v.getY() > y - VEHICLE_RADIUS && v.getY() < y + height + VEHICLE_RADIUS;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public boolean isActive() { return active; }

    public void setActive(boolean active) {
        this.active = active;
    }
}